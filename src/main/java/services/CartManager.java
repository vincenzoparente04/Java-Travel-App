package services;

import domain.CartItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CartManager {

    private static CartManager instance;

    private final List<CartItem> cart;

    private CartManager() {
        this.cart = new ArrayList<>();
    }

    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public List<CartItem> getCart() {
        return cart;
    }

    public void addToCart(long productId, int quantity, LocalDate bookingDate) {
        if (quantity <= 0) {
            quantity = 1;
        }

        CartItem existing = findItem(productId);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            return;
        }

        cart.add(new CartItem(productId, quantity, bookingDate));
    }

    public void removeFromCart(long productId) {
        Iterator<CartItem> it = cart.iterator();
        while (it.hasNext()) {
            CartItem item = it.next();
            if (item.getProductId() == productId) {
                it.remove();
                return;
            }
        }
    }

    public void clearCart() {
        cart.clear();
    }

    private CartItem findItem(long productId) {
        for (CartItem item : cart) {
            if (item.getProductId() == productId) {
                return item;
            }
        }
        return null;
    }
}
