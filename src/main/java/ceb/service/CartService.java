package ceb.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;

import ceb.model.CartItem;
import ceb.model.Product;

@Service
@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class CartService {

    private final Map<Integer, CartItem> cart = new LinkedHashMap<>();

    public void add(Product p, int qty) {
        if (p == null || p.getId() == null) {
            return;
        }
        int safeQty = Math.max(1, qty);
        CartItem existing = cart.get(p.getId());
        if (existing == null) {
            cart.put(p.getId(), new CartItem(p, safeQty));
        } else {
            existing.setQuantity(existing.getQuantity() + safeQty);
        }
    }

    public void add(Product p) {
        add(p, 1);
    }

    public void remove(int productId) {
        cart.remove(productId);
    }

    public void update(int productId, int quantity) {
        if (quantity <= 0) {
            cart.remove(productId);
            return;
        }
        CartItem item = cart.get(productId);
        if (item != null) {
            item.setQuantity(quantity);
        }
    }

    public void clear() {
        cart.clear();
    }

    public Collection<CartItem> getItems() {
        return new ArrayList<>(cart.values());
    }

    public List<CartItem> getItemList() {
        return new ArrayList<>(cart.values());
    }

    public boolean isEmpty() {
        return cart.isEmpty();
    }

    public int getTotalQuantity() {
        return cart.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public long getTotalAmount() {
        return cart.values().stream().mapToLong(CartItem::getTotalPrice).sum();
    }
}
