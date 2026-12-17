package ceb.model;

public class Category {
    private Integer maLoaiThe;
    private String tenLoaiThe;
    private String nhaPhatHanh;
    private String moTa;

    public Category() {
    }

    public Category(Integer maLoaiThe, String tenLoaiThe) {
        this.maLoaiThe = maLoaiThe;
        this.tenLoaiThe = tenLoaiThe;
    }

    public Category(Integer maLoaiThe, String tenLoaiThe, String nhaPhatHanh, String moTa) {
        this.maLoaiThe = maLoaiThe;
        this.tenLoaiThe = tenLoaiThe;
        this.nhaPhatHanh = nhaPhatHanh;
        this.moTa = moTa;
    }

    public String getTenLoaiThe() {
        return tenLoaiThe;
    }

    public void setTenLoaiThe(String tenLoaiThe) {
        this.tenLoaiThe = tenLoaiThe;
    }

    public Integer getMaLoaiThe() {
        return maLoaiThe;
    }

    public void setMaLoaiThe(Integer maLoaiThe) {
        this.maLoaiThe = maLoaiThe;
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
}
