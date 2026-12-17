package ceb.model;

import java.time.LocalDateTime;

public class CardCode {
    private Long maCode;
    private Integer maThe;
    private String tenThe;
    private Integer maLo;
    private String serialNumber;
    private String pinEncrypted;
    private String pinHash;
    private String trangThai;
    private LocalDateTime hanSuDung;
    private Integer reservedOrderId;
    private LocalDateTime reservedUntil;

    public Long getMaCode() {
        return maCode;
    }

    public void setMaCode(Long maCode) {
        this.maCode = maCode;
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

    public Integer getMaLo() {
        return maLo;
    }

    public void setMaLo(Integer maLo) {
        this.maLo = maLo;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getPinEncrypted() {
        return pinEncrypted;
    }

    public void setPinEncrypted(String pinEncrypted) {
        this.pinEncrypted = pinEncrypted;
    }

    public String getPinHash() {
        return pinHash;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getHanSuDung() {
        return hanSuDung;
    }

    public void setHanSuDung(LocalDateTime hanSuDung) {
        this.hanSuDung = hanSuDung;
    }

    public Integer getReservedOrderId() {
        return reservedOrderId;
    }

    public void setReservedOrderId(Integer reservedOrderId) {
        this.reservedOrderId = reservedOrderId;
    }

    public LocalDateTime getReservedUntil() {
        return reservedUntil;
    }

    public void setReservedUntil(LocalDateTime reservedUntil) {
        this.reservedUntil = reservedUntil;
    }
}
