package ceb.model;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderDetail {
    private Integer id;
    private Order order;
    private Product product;
    private Integer soLuong;
    private Double donGia;
    private String formattedAmount;
    private List<DeliveredCard> deliveredCards = new ArrayList<>();

    public OrderDetail() {
    }

    public OrderDetail(Integer id, Order order, Product product, Integer soLuong, Double donGia, String formattedAmount) {
        this.id = id;
        this.order = order;
        this.product = product;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.formattedAmount = formattedAmount;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public Double getDonGia() {
        return donGia == null ? 0.0 : donGia;
    }

    public void setDonGia(Double donGia) {
        this.donGia = donGia;
    }

    public String getFormattedAmount() {
        if (formattedAmount != null) {
            return formattedAmount;
        }
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"))
                .format(Math.round(getDonGia() * (soLuong == null ? 0 : soLuong))) + " ₫";
    }

    public void setFormattedAmount(String formattedAmount) {
        this.formattedAmount = formattedAmount;
    }

    public List<DeliveredCard> getDeliveredCards() {
        return deliveredCards;
    }

    public void setDeliveredCards(List<DeliveredCard> deliveredCards) {
        this.deliveredCards = deliveredCards;
    }
}
