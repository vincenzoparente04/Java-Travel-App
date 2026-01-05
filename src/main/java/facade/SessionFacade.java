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
import domain.UserRole;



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

    public boolean register(String username, String password, UserRole role, String email, String country) {
        return userManager.register(username, password, role, email, country);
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

    public void addToCart(long productId, int quantity, LocalDate bookingDate) {
        cartManager.addToCart(productId, quantity, bookingDate);
    }

    public void removeFromCart(long productId) {
        cartManager.removeFromCart(productId);
    }

    public void clearCart() {
        cartManager.clearCart();
    }

    // ---- CHECKOUT ----

    public boolean checkout() {
        if (currentUser == null) return false;

        return bookingManager.checkout(
                currentUser.getUsername(),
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
