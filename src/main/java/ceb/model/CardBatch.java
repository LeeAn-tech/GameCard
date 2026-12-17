package ceb.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CardBatch {
    private Integer maLo;
    private Integer maThe;
    private String tenThe;
    private String nhaCungCap;
    private Integer soLuong;
    private BigDecimal giaNhap;
    private String nguoiNhap;
    private LocalDateTime ngayNhap;
    private String ghiChu;

    public Integer getMaLo() {
        return maLo;
    }

    public void setMaLo(Integer maLo) {
        this.maLo = maLo;
    }

    public Integer getMaThe() {
        return maThe;
    }

    public void setMaThe(Integer maThe) {
        this.maThe = maThe;
    }

    public String getTenThe() {
        return tenThe;
    }

    public void setTenThe(String tenThe) {
        this.tenThe = tenThe;
    }

    public String getNhaCungCap() {
        return nhaCungCap;
    }

    public void setNhaCungCap(String nhaCungCap) {
        this.nhaCungCap = nhaCungCap;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getGiaNhap() {
        return giaNhap;
    }

    public void setGiaNhap(BigDecimal giaNhap) {
        this.giaNhap = giaNhap;
    }

    public String getNguoiNhap() {
        return nguoiNhap;
    }

    public void setNguoiNhap(String nguoiNhap) {
        this.nguoiNhap = nguoiNhap;
    }

    public LocalDateTime getNgayNhap() {
        return ngayNhap;
    }

    public void setNgayNhap(LocalDateTime ngayNhap) {
        this.ngayNhap = ngayNhap;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
