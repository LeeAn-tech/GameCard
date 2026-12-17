package ceb.model;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;

public class Order {
    private Integer id;
    private String orderCode;
    private User user;
    private LocalDateTime ngayDat;
    private Double tongTien;
    private Double giamGia = 0.0;
    private String voucherCode;
    private String paymentMethod = "WALLET";
    private String trangThai;

    public Order() {
    }

    public Order(User user, LocalDateTime ngayDat, Double tongTien, String trangThai) {
        this.user = user;
        this.ngayDat = ngayDat;
        this.tongTien = tongTien;
        this.trangThai = trangThai;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOrderCode() {
        if (orderCode != null && !orderCode.isBlank()) {
            return orderCode;
        }
        return id != null ? String.format("GC-%06d", id) : "GC-NEW";
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getNgayDat() {
        return ngayDat;
    }

    public void setNgayDat(LocalDateTime ngayDat) {
        this.ngayDat = ngayDat;
    }

    public Double getTongTien() {
        return tongTien == null ? 0.0 : tongTien;
    }

    public void setTongTien(Double tongTien) {
        this.tongTien = tongTien;
    }

    public Double getGiamGia() {
        return giamGia == null ? 0.0 : giamGia;
    }

    public void setGiamGia(Double giamGia) {
        this.giamGia = giamGia;
    }

    public String getVoucherCode() {
        return voucherCode;
    }

    public void setVoucherCode(String voucherCode) {
        this.voucherCode = voucherCode;
    }

    public String getPaymentMethod() {
        return paymentMethod == null ? "WALLET" : paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public boolean isPaidLike() {
        return "PAID".equalsIgnoreCase(trangThai)
                || "DELIVERED".equalsIgnoreCase(trangThai)
                || "DA_THANH_TOAN".equalsIgnoreCase(trangThai)
                || "Hoàn tất".equalsIgnoreCase(trangThai);
    }

    public boolean isPendingLike() {
        return "PENDING".equalsIgnoreCase(trangThai)
                || "PENDING_PAYMENT".equalsIgnoreCase(trangThai)
                || "CHO_XU_LY".equalsIgnoreCase(trangThai)
                || "Đang xử lý".equalsIgnoreCase(trangThai);
    }

    public boolean isCancelledLike() {
        return "CANCELLED".equalsIgnoreCase(trangThai)
                || "REFUNDED".equalsIgnoreCase(trangThai)
                || "Đã hủy".equalsIgnoreCase(trangThai);
    }

    public String getTrangThaiLabel() {
        if (isPaidLike()) {
            return "Đã giao mã thẻ";
        }
        if ("REFUNDED".equalsIgnoreCase(trangThai)) {
            return "Đã hoàn tiền";
        }
        if (isCancelledLike()) {
            return "Đã hủy";
        }
        if (isPendingLike()) {
            return "Chờ thanh toán";
        }
        return trangThai;
    }

    public String getTongTienFormatted() {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"))
                .format(Math.round(getTongTien())) + " ₫";
    }
}
