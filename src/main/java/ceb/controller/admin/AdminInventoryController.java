package ceb.controller.admin;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ceb.repository.AuditLogRepository;
import ceb.repository.CardVaultRepository;
import ceb.repository.ProductRepository;
import ceb.service.AdminOperationsService;
import ceb.service.AdminOperationsService.ImportResult;

@Controller
@RequestMapping("/admin")
public class AdminInventoryController {

    @Autowired
    private CardVaultRepository cardVaultRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AdminOperationsService adminOps;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping("/inventory")
    public String inventory(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "status", required = false) String status,
            Model model) {
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("stockSummary", cardVaultRepository.stockSummaryByProduct());
        model.addAttribute("batches", cardVaultRepository.findAllBatches());
        model.addAttribute("cardCodes", cardVaultRepository.findRecentCodes(keyword, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        return "admin/inventory/index";
    }

    @PostMapping("/inventory/import")
    public String importCards(
            @RequestParam("productId") Integer productId,
            @RequestParam("supplier") String supplier,
            @RequestParam(value = "importPrice", required = false) BigDecimal importPrice,
            @RequestParam(value = "note", required = false) String note,
            @RequestParam("rawLines") String rawLines,
            Authentication auth,
            RedirectAttributes redirect) {
        String actor = auth != null ? auth.getName() : "admin";
        ImportResult res = adminOps.importCardBatch(productId, supplier, importPrice, note, rawLines, actor);
        if (!res.errors.isEmpty()) {
            redirect.addFlashAttribute("importErrors", res.errors);
            redirect.addFlashAttribute("error", "Nhập lô thất bại: phát hiện " + res.errors.size() + " lỗi.");
        } else {
            redirect.addFlashAttribute("success", "Nhập thành công lô #" + res.batchId + " gồm " + res.importedCount + " mã thẻ (đã mã hóa AES-256)!");
        }
        return "redirect:/admin/inventory";
    }

    @PostMapping("/inventory/card-status")
    public String updateCardStatus(
            @RequestParam("maCode") Long maCode,
            @RequestParam("status") String status,
            Authentication auth,
            RedirectAttributes redirect) {
        cardVaultRepository.updateCardStatus(maCode, status);
        auditLogRepository.log(auth != null ? auth.getName() : "admin", "UPDATE_CARD_STATUS",
                "Thẻ #" + maCode + " -> " + status);
        redirect.addFlashAttribute("success", "Đã cập nhật trạng thái mã thẻ #" + maCode + " thành " + status);
        return "redirect:/admin/inventory";
    }

    @GetMapping("/audit-logs")
    public String auditLogs(Model model) {
        model.addAttribute("logs", auditLogRepository.findRecent());
        return "admin/audit-logs";
    }
}
