package ceb.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;

public class User {
    private Integer id;
    private String username;
    private String password;
    private String email;
    private String role = "USER";
    private BigDecimal walletBalance = BigDecimal.ZERO;
    private String status = "ACTIVE";
    private LocalDateTime createdAt;

    public User() {
    }

    public User(Integer id, String username, String password, String email, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public BigDecimal getWalletBalance() {
        return walletBalance == null ? BigDecimal.ZERO : walletBalance;
    }

    public void setWalletBalance(BigDecimal walletBalance) {
        this.walletBalance = walletBalance == null ? BigDecimal.ZERO : walletBalance;
    }

    public String getStatus() {
        return status == null ? "ACTIVE" : status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getWalletBalanceFormatted() {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"))
                .format(getWalletBalance().longValue()) + " ₫";
    }
}
