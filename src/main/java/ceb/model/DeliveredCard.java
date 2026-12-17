package ceb.model;

import java.time.LocalDateTime;

public class DeliveredCard {
    private Integer id;
    private Integer maChiTiet;
    private Long maCode;
    private String productName;
    private String serialNumber;
    private String pinPlain;
    private String pinMasked;
    private String cardStatus;
    private LocalDateTime hanSuDung;
    private LocalDateTime ngayGiao;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getMaChiTiet() {
        return maChiTiet;
    }

    public void setMaChiTiet(Integer maChiTiet) {
        this.maChiTiet = maChiTiet;
    }

    public Long getMaCode() {
        return maCode;
    }

    public void setMaCode(Long maCode) {
        this.maCode = maCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getPinPlain() {
        return pinPlain;
    }

    public void setPinPlain(String pinPlain) {
        this.pinPlain = pinPlain;
    }

    public String getPinMasked() {
        return pinMasked;
    }

    public void setPinMasked(String pinMasked) {
        this.pinMasked = pinMasked;
    }

    public String getCardStatus() {
        return cardStatus;
    }

    public void setCardStatus(String cardStatus) {
        this.cardStatus = cardStatus;
    }

    public LocalDateTime getHanSuDung() {
        return hanSuDung;
    }

    public void setHanSuDung(LocalDateTime hanSuDung) {
        this.hanSuDung = hanSuDung;
    }

    public LocalDateTime getNgayGiao() {
        return ngayGiao;
    }

    public void setNgayGiao(LocalDateTime ngayGiao) {
        this.ngayGiao = ngayGiao;
    }
}
