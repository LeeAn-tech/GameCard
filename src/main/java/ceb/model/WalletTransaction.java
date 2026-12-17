package ceb.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;

public class WalletTransaction {
    private Integer maGiaoDich;
    private Integer maNguoiDung;
    private String loaiGiaoDich;
    private BigDecimal soTien;
    private BigDecimal soDuSau;
    private String moTa;
    private LocalDateTime ngayTao;

    public Integer getMaGiaoDich() {
        return maGiaoDich;
    }

    public void setMaGiaoDich(Integer maGiaoDich) {
        this.maGiaoDich = maGiaoDich;
    }

    public Integer getMaNguoiDung() {
        return maNguoiDung;
    }

    public void setMaNguoiDung(Integer maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String getLoaiGiaoDich() {
        return loaiGiaoDich;
    }

    public void setLoaiGiaoDich(String loaiGiaoDich) {
        this.loaiGiaoDich = loaiGiaoDich;
    }

    public BigDecimal getSoTien() {
        return soTien == null ? BigDecimal.ZERO : soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public BigDecimal getSoDuSau() {
        return soDuSau == null ? BigDecimal.ZERO : soDuSau;
    }

    public void setSoDuSau(BigDecimal soDuSau) {
        this.soDuSau = soDuSau;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public String getSoTienFormatted() {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"))
                .format(getSoTien().longValue()) + " ₫";
    }

    public String getSoDuSauFormatted() {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"))
                .format(getSoDuSau().longValue()) + " ₫";
    }
}
