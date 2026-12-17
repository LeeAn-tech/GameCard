package ceb.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ceb.model.Order;
import ceb.model.SupportTicket;
import ceb.model.User;
import ceb.repository.AuditLogRepository;
import ceb.repository.CardVaultRepository;
import ceb.repository.OrderRepository;
import ceb.repository.SupportTicketRepository;
import ceb.repository.UserRepository;
import ceb.repository.WalletRepository;
import ceb.security.CardCryptoService;

@Service
public class AdminOperationsService {

    @Autowired
    private CardVaultRepository cardVaultRepository;

    @Autowired
    private CardCryptoService crypto;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private SupportTicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private OrderRepository orderRepository;

    public static class ImportResult {
        public int importedCount;
        public List<String> errors = new ArrayList<>();
        public Integer batchId;
    }

    /**
     * Imports raw lines of "SERIAL,PIN" (or "SERIAL|PIN") into encrypted CARD_CODE vault.
     */
    @Transactional(rollbackFor = Exception.class)
    public ImportResult importCardBatch(Integer productId, String supplier, BigDecimal importPrice,
            String note, String rawLines, String adminUsername) {
        ImportResult result = new ImportResult();
        if (rawLines == null || rawLines.isBlank()) {
            result.errors.add("Danh sách mã thẻ đang trống.");
            return result;
        }

        String[] lines = rawLines.split("\\r?\\n");
        List<String[]> parsed = new ArrayList<>();
        Set<String> seenSerials = new HashSet<>();
        Set<String> seenPinHashes = new HashSet<>();

        int lineNo = 0;
        for (String line : lines) {
            lineNo++;
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;

            String[] parts = trimmed.split("[,;|\\t]+");
            if (parts.length < 2) {
                result.errors.add("Dòng " + lineNo + ": Sai định dạng (cần SERIAL,PIN).");
                continue;
            }
            String serial = parts[0].trim().toUpperCase();
            String pin = parts[1].trim();
            if (serial.length() < 4 || pin.length() < 4) {
                result.errors.add("Dòng " + lineNo + ": Serial hoặc PIN quá ngắn.");
                continue;
            }
            String pinHash = crypto.sha256(pin);
            if (!seenSerials.add(serial) || !seenPinHashes.add(pinHash)) {
                result.errors.add("Dòng " + lineNo + ": Bị trùng lặp ngay trong danh sách nhập (" + serial + ").");
                continue;
            }
            if (cardVaultRepository.existsSerialOrPinHash(serial, pinHash)) {
                result.errors.add("Dòng " + lineNo + ": Serial hoặc mã PIN đã tồn tại trong kho (" + serial + ").");
                continue;
            }
            parsed.add(new String[]{serial, pin, pinHash});
        }

        if (!result.errors.isEmpty() || parsed.isEmpty()) {
            return result;
        }

        Integer batchId = cardVaultRepository.createBatch(
                productId,
                supplier == null || supplier.isBlank() ? "NPP Trực Tiếp" : supplier.trim(),
                parsed.size(),
                importPrice == null ? BigDecimal.ZERO : importPrice,
                adminUsername,
                note);

        LocalDateTime expiry = LocalDateTime.now().plusYears(2);
        for (String[] row : parsed) {
            String encryptedPin = crypto.encrypt(row[1]);
            cardVaultRepository.insertCardCode(productId, batchId, row[0], encryptedPin, row[2], expiry);
        }

        auditLogRepository.log(adminUsername, "IMPORT_CARD_BATCH",
                "Nhập lô #" + batchId + " (" + parsed.size() + " thẻ) cho sản phẩm #" + productId);

        result.batchId = batchId;
        result.importedCount = parsed.size();
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void resolveTicket(Integer ticketId, String action, BigDecimal refundAmount, String adminNote, String adminUsername) {
        SupportTicket ticket = ticketRepository.findById(ticketId);
        if (ticket == null) {
            return;
        }
        if ("REFUND".equalsIgnoreCase(action)) {
            if (ticket.getMaCode() != null) {
                cardVaultRepository.updateCardStatus(ticket.getMaCode(), "DEFECTIVE");
            }
            if (refundAmount != null && refundAmount.compareTo(BigDecimal.ZERO) > 0) {
                userRepository.creditWallet(ticket.getMaNguoiDung(), refundAmount);
                User updated = userRepository.findById(ticket.getMaNguoiDung());
                walletRepository.recordTransaction(
                        ticket.getMaNguoiDung(),
                        "REFUND",
                        refundAmount,
                        updated.getWalletBalance(),
                        "Hoàn tiền thẻ lỗi Ticket #" + ticketId);
            }
            if (ticket.getMaDonHang() != null) {
                Order order = orderRepository.findById(ticket.getMaDonHang());
                if (order != null) {
                    orderRepository.updateStatus(order.getId(), "REFUNDED");
                }
            }
            ticketRepository.resolve(ticketId, "RESOLVED", adminNote);
            auditLogRepository.log(adminUsername, "RESOLVE_TICKET_REFUND",
                    "Ticket #" + ticketId + " hoàn " + refundAmount + " đ cho user #" + ticket.getMaNguoiDung());
        } else if ("REJECT".equalsIgnoreCase(action)) {
            ticketRepository.resolve(ticketId, "REJECTED", adminNote);
            auditLogRepository.log(adminUsername, "REJECT_TICKET", "Từ chối Ticket #" + ticketId);
        } else {
            ticketRepository.resolve(ticketId, "RESOLVED", adminNote);
            auditLogRepository.log(adminUsername, "RESOLVE_TICKET", "Giải quyết Ticket #" + ticketId);
        }
    }
}
