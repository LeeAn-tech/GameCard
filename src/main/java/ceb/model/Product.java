package ceb.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class Product {
    private Integer id;
    private String tenThe;
    private String menhGia;
    private BigDecimal giaBan;
    private String hinhAnh;
    private String nhaPhatHanh;
    private String moTa;
    private Integer nguongCanhBao = 5;
    private Boolean active = true;
    private int availableStock;
    private Category category;

    public Product() {
    }

    public Product(Integer id, String tenThe, String menhGia, String hinhAnh, Category category) {
        this.id = id;
        this.tenThe = tenThe;
        this.menhGia = menhGia;
        this.hinhAnh = hinhAnh;
        this.category = category;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTenThe() {
        return tenThe;
    }

    public void setTenThe(String tenThe) {
        this.tenThe = tenThe;
    }

    public String getMenhGia() {
        return menhGia;
    }

    public void setMenhGia(String menhGia) {
        this.menhGia = menhGia;
    }

    public BigDecimal getGiaBan() {
        return giaBan;
    }

    public void setGiaBan(BigDecimal giaBan) {
        this.giaBan = giaBan;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
    }

    public String getNhaPhatHanh() {
        return nhaPhatHanh;
    }

    public void setNhaPhatHanh(String nhaPhatHanh) {
        this.nhaPhatHanh = nhaPhatHanh;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public Integer getNguongCanhBao() {
        return nguongCanhBao == null ? 5 : nguongCanhBao;
    }

    public void setNguongCanhBao(Integer nguongCanhBao) {
        this.nguongCanhBao = nguongCanhBao;
    }

    public Boolean getActive() {
        return active == null || active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public int getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(int availableStock) {
        this.availableStock = availableStock;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    /**
     * Parses face value safely even when SQL Server DECIMAL returns "50000.00".
     */
    public long getMenhGiaNumber() {
        if (menhGia == null || menhGia.isBlank()) {
            return 0L;
        }
        try {
            return new BigDecimal(menhGia.trim().replace(",", "")).longValue();
        } catch (NumberFormatException ex) {
            return 0L;
        }
    }

    /**
     * Effective selling price (discounted price if configured, otherwise face value).
     */
    public long getEffectivePriceNumber() {
        if (giaBan != null && giaBan.longValue() > 0) {
            return giaBan.longValue();
        }
        return getMenhGiaNumber();
    }

    public int getDiscountPercent() {
        long face = getMenhGiaNumber();
        long sale = getEffectivePriceNumber();
        if (face <= 0 || sale >= face) {
            return 0;
        }
        return (int) Math.round(((double) (face - sale) / face) * 100.0);
    }

    public String getMenhGiaFormatted() {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(getMenhGiaNumber()) + " ₫";
    }

    public String getGiaBanFormatted() {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(getEffectivePriceNumber()) + " ₫";
    }

    public boolean isLowStock() {
        return availableStock > 0 && availableStock <= getNguongCanhBao();
    }
}
