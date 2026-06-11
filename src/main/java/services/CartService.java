package services;

import domain.CartItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * In-memory shopping cart for the current session.
 */
public class CartService {

    private final List<CartItem> cart = new ArrayList<>();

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
        cart.removeIf(item -> item.getProductId() == productId);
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
