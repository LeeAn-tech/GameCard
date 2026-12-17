package ceb.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Voucher {
    private Integer maVoucher;
    private String code;
    private String loaiGiam = "PERCENT";
    private BigDecimal giaTriGiam;
    private BigDecimal donToiThieu = BigDecimal.ZERO;
    private Integer soLuotConLai = 100;
    private LocalDateTime hanSuDung;
    private Boolean trangThai = true;

    public Integer getMaVoucher() {
        return maVoucher;
    }

    public void setMaVoucher(Integer maVoucher) {
        this.maVoucher = maVoucher;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLoaiGiam() {
        return loaiGiam;
    }

    public void setLoaiGiam(String loaiGiam) {
        this.loaiGiam = loaiGiam;
    }

    public BigDecimal getGiaTriGiam() {
        return giaTriGiam == null ? BigDecimal.ZERO : giaTriGiam;
    }

    public void setGiaTriGiam(BigDecimal giaTriGiam) {
        this.giaTriGiam = giaTriGiam;
    }

    public BigDecimal getDonToiThieu() {
        return donToiThieu == null ? BigDecimal.ZERO : donToiThieu;
    }

    public void setDonToiThieu(BigDecimal donToiThieu) {
        this.donToiThieu = donToiThieu;
    }

    public Integer getSoLuotConLai() {
        return soLuotConLai == null ? 0 : soLuotConLai;
    }

    public void setSoLuotConLai(Integer soLuotConLai) {
        this.soLuotConLai = soLuotConLai;
    }

    public LocalDateTime getHanSuDung() {
        return hanSuDung;
    }

    public void setHanSuDung(LocalDateTime hanSuDung) {
        this.hanSuDung = hanSuDung;
    }

    public Boolean getTrangThai() {
        return trangThai == null || trangThai;
    }

    public void setTrangThai(Boolean trangThai) {
        this.trangThai = trangThai;
    }

    public double calculateDiscount(double subtotal) {
        if (!getTrangThai() || getSoLuotConLai() <= 0) {
            return 0.0;
        }
        if (hanSuDung != null && hanSuDung.isBefore(LocalDateTime.now())) {
            return 0.0;
        }
        if (subtotal < getDonToiThieu().doubleValue()) {
            return 0.0;
        }
        double discount;
        if ("PERCENT".equalsIgnoreCase(loaiGiam)) {
            discount = Math.floor(subtotal * getGiaTriGiam().doubleValue() / 100.0);
        } else {
            discount = getGiaTriGiam().doubleValue();
        }
        return Math.min(discount, subtotal);
    }
}
