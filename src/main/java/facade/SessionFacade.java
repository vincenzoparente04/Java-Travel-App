package facade;

import domain.AbstractUser;
import domain.Product;
import services.BookingManager;
import services.CartManager;
import services.ProductManager;
import services.UserManager;

import domain.CartItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SessionFacade {

    private static volatile SessionFacade instance;

    private final UserManager userManager;
    private final CartManager cartManager;
    private final BookingManager bookingManager;
    private final ProductManager productManager;

    private AbstractUser currentUser;

    private SessionFacade() {
        this.userManager = UserManager.getInstance();
        this.cartManager = CartManager.getInstance();
        this.bookingManager = BookingManager.getInstance();
        this.productManager = ProductManager.getInstance();

    }

    public static SessionFacade getInstance() {
        if (instance == null) {
            synchronized (SessionFacade.class) {
                if (instance == null) {
                    instance = new SessionFacade();
                }
            }
        }
        return instance;
    }

    public boolean login(String username, String password) {
        AbstractUser user = userManager.login(username, password);
        if (user == null) return false;

        currentUser = user;
        return true;
    }

    public boolean register(String username, String password) {
        return userManager.register(username, password);
    }

    public void logout() {
        currentUser = null;
        cartManager.clearCart();

    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public AbstractUser getCurrentUser() {
        return currentUser;
    }

    // ---- CART delegation ----

    public List<CartItem> getCart() {
        return cartManager.getCart();
    }

    public void addToCart(long productId, int quantity) {
        cartManager.addToCart(productId, quantity);
    }

    public void removeFromCart(long productId) {
        cartManager.removeFromCart(productId);
    }

    public void clearCart() {
        cartManager.clearCart();
    }

    // ---- CHECKOUT ----

    public boolean checkout(LocalDate date) {
        if (currentUser == null) return false;

        return bookingManager.checkout(
                currentUser.getUsername(),
                date,
                cartManager.getCart()
        );
    }

    // --- products ---
    public List<Product> getAllProducts() {
        return productManager.getAllProducts();
    }

    public boolean addProduct(String name, String description, double price) {
        if (currentUser == null) return false;

        String providerUsername = currentUser.getUsername();
        return productManager.addProduct(providerUsername, name, description, price);
    }

    // booking
    public List<domain.Booking> getMyBookings() {
        if (currentUser == null) return java.util.Collections.emptyList();
        return bookingManager.getByUsername(currentUser.getUsername());
    }

}
