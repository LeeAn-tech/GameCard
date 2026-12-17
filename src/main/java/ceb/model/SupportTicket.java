package ceb.model;

import java.time.LocalDateTime;

public class SupportTicket {
    private Integer maTicket;
    private Integer maNguoiDung;
    private String username;
    private Integer maDonHang;
    private Long maCode;
    private String serialNumber;
    private String tieuDe;
    private String noiDung;
    private String trangThai = "OPEN";
    private String phanHoiAdmin;
    private LocalDateTime ngayTao;

    public Integer getMaTicket() {
        return maTicket;
    }

    public void setMaTicket(Integer maTicket) {
        this.maTicket = maTicket;
    }

    public Integer getMaNguoiDung() {
        return maNguoiDung;
    }

    public void setMaNguoiDung(Integer maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getMaDonHang() {
        return maDonHang;
    }

    public void setMaDonHang(Integer maDonHang) {
        this.maDonHang = maDonHang;
    }

    public Long getMaCode() {
        return maCode;
    }

    public void setMaCode(Long maCode) {
        this.maCode = maCode;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getPhanHoiAdmin() {
        return phanHoiAdmin;
    }

    public void setPhanHoiAdmin(String phanHoiAdmin) {
        this.phanHoiAdmin = phanHoiAdmin;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
