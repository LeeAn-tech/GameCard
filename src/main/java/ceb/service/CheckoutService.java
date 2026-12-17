package ceb.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ceb.model.CardCode;
import ceb.model.CartItem;
import ceb.model.Order;
import ceb.model.OrderDetail;
import ceb.model.User;
import ceb.model.Voucher;
import ceb.repository.CardVaultRepository;
import ceb.repository.OrderDetailRepository;
import ceb.repository.OrderRepository;
import ceb.repository.UserRepository;
import ceb.repository.VoucherRepository;
import ceb.repository.WalletRepository;

@Service
public class CheckoutService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private CardVaultRepository cardVaultRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private VoucherRepository voucherRepository;

    public static class CheckoutException extends RuntimeException {
        public CheckoutException(String message) {
            super(message);
        }
    }

    /**
     * Places an order, applies optional voucher, locks card inventory atomically,
     * processes payment (WALLET or VIETQR), and delivers encrypted card codes immediately.
     */
    @Transactional(rollbackFor = Exception.class)
    public Order placeAndFulfillOrder(User user, List<CartItem> items, String voucherCode, String paymentMethod) {
        if (user == null || items == null || items.isEmpty()) {
            throw new CheckoutException("Giỏ hàng trống hoặc chưa đăng nhập.");
        }

        // Release any stale reservations before allocating
        cardVaultRepository.releaseExpiredReservations();

        double subtotal = items.stream().mapToDouble(CartItem::getTotalPrice).sum();
        double discount = 0.0;
        Voucher appliedVoucher = null;

        if (voucherCode != null && !voucherCode.isBlank()) {
            appliedVoucher = voucherRepository.findByCode(voucherCode);
            if (appliedVoucher == null) {
                throw new CheckoutException("Mã giảm giá không tồn tại.");
            }
            discount = appliedVoucher.calculateDiscount(subtotal);
            if (discount <= 0) {
                throw new CheckoutException("Mã giảm giá không hợp lệ hoặc chưa đạt giá trị đơn tối thiểu.");
            }
        }

        double finalAmount = Math.max(0.0, subtotal - discount);
        String method = (paymentMethod == null || paymentMethod.isBlank()) ? "WALLET" : paymentMethod.toUpperCase();

        // Create order first to get generated Order ID for card reservation
        Order order = new Order(user, LocalDateTime.now(), finalAmount, "PENDING_PAYMENT");
        order.setGiamGia(discount);
        order.setVoucherCode(appliedVoucher != null ? appliedVoucher.getCode() : null);
        order.setPaymentMethod(method);
        orderRepository.save(order);

        // Lock & reserve cards per item
        Map<Integer, List<CardCode>> reservedByProduct = new LinkedHashMap<>();
        for (CartItem item : items) {
            int qty = item.getQuantity();
            Integer productId = item.getProduct().getId();
            List<CardCode> reserved = cardVaultRepository.lockAndReserveCards(productId, qty, order.getId());
            if (reserved.size() < qty) {
                throw new CheckoutException("Sản phẩm \"" + item.getProduct().getTenThe()
                        + "\" không đủ mã thẻ trong kho (còn "
                        + cardVaultRepository.countAvailableByProduct(productId) + " thẻ).");
            }
            reservedByProduct.put(productId, reserved);
        }

        // Process payment
        if ("WALLET".equals(method)) {
            BigDecimal amountBd = BigDecimal.valueOf(finalAmount);
            int debited = userRepository.debitWalletIfEnough(user.getId(), amountBd);
            if (debited == 0) {
                throw new CheckoutException("Số dư Ví GameCard không đủ! Vui lòng nạp thêm tiền hoặc chọn thanh toán VietQR.");
            }
            User updatedUser = userRepository.findById(user.getId());
            walletRepository.recordTransaction(
                    user.getId(),
                    "PURCHASE",
                    amountBd.negate(),
                    updatedUser.getWalletBalance(),
                    "Thanh toán đơn hàng " + order.getOrderCode());
        }

        if (appliedVoucher != null) {
            voucherRepository.decrementUsage(appliedVoucher.getMaVoucher());
        }

        // Save OrderDetails & deliver cards
        for (CartItem item : items) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(item.getProduct());
            detail.setSoLuong(item.getQuantity());
            detail.setDonGia((double) item.getPrice());
            orderDetailRepository.save(detail);

            List<CardCode> cards = reservedByProduct.get(item.getProduct().getId());
            cardVaultRepository.markCardsSoldAndLink(detail.getId(), cards);
        }

        order.setTrangThai("DELIVERED");
        orderRepository.updateStatus(order.getId(), "DELIVERED");
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public User topUpWallet(Integer userId, BigDecimal amount, String methodLabel) {
        if (amount == null || amount.compareTo(new BigDecimal("10000")) < 0) {
            throw new CheckoutException("Số tiền nạp tối thiểu là 10.000 ₫.");
        }
        userRepository.creditWallet(userId, amount);
        User updated = userRepository.findById(userId);
        walletRepository.recordTransaction(
                userId,
                "TOPUP",
                amount,
                updated.getWalletBalance(),
                "Nạp tiền vào ví qua " + methodLabel);
        return updated;
    }

    public List<OrderDetail> getOrderDetailsWithCards(Integer orderId) {
        List<OrderDetail> details = orderDetailRepository.findByOrderId(orderId);
        for (OrderDetail d : details) {
            d.setDeliveredCards(cardVaultRepository.findDeliveredCardsByOrderDetailId(d.getId()));
        }
        return details;
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelPendingOrder(Integer orderId) {
        Order order = orderRepository.findById(orderId);
        if (order != null && order.isPendingLike()) {
            cardVaultRepository.releaseReservedByOrder(orderId);
            orderRepository.updateStatus(orderId, "CANCELLED");
        }
    }
}
