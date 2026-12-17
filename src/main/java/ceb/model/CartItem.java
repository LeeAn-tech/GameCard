package ceb.model;

import java.text.NumberFormat;
import java.util.Locale;

public class CartItem {

    private final Product product;
    private int quantity;
    private String formattedPrice;
    private String formattedTotalPrice;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void increaseQuantity() {
        this.quantity++;
    }

    public long getPrice() {
        return product == null ? 0L : product.getEffectivePriceNumber();
    }

    public long getTotalPrice() {
        return getPrice() * quantity;
    }

    public long getMenhGiaNumber() {
        return product == null ? 0L : product.getMenhGiaNumber();
    }

    public String getFormattedPrice() {
        if (formattedPrice != null) {
            return formattedPrice;
        }
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(getPrice()) + " ₫";
    }

    public void setFormattedPrice(String formattedPrice) {
        this.formattedPrice = formattedPrice;
    }

    public String getFormattedTotalPrice() {
        if (formattedTotalPrice != null) {
            return formattedTotalPrice;
        }
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(getTotalPrice()) + " ₫";
    }

    public void setFormattedTotalPrice(String formattedTotalPrice) {
        this.formattedTotalPrice = formattedTotalPrice;
    }
}
