package services;

import domain.Booking;
import domain.CartItem;
import persistance.dao.booking.BookingDAO;
import persistance.factory.AbstractFactory;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class BookingManager {

    private static BookingManager instance;

    private final BookingDAO bookingDAO;

    private BookingManager() {
        AbstractFactory f = AbstractFactory.getInstance();
        this.bookingDAO = f.getBookingDAO();
    }

    public static BookingManager getInstance() {
        if (instance == null) {
            instance = new BookingManager();
        }
        return instance;
    }

    public boolean checkout(String username, List<CartItem> cart) {
        if (username == null || username.isBlank()) return false;
        if (cart == null || cart.isEmpty()) return false;

        for (CartItem item : cart) {

            LocalDate bookingDate = item.getBookingDate();
            if (bookingDate == null) return false;

            int quantity = item.getQuantity();
            if (quantity <= 0) quantity = 1;


            for (int i = 0; i < quantity; i++) {
                bookingDAO.addBooking(username, item.getProductId(), bookingDate);
            }
        }

        cart.clear();
        return true;
    }

    public List<Booking> getByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Collections.emptyList();
        }
        return bookingDAO.getByUsername(username);
    }

    public boolean delete(long bookingId) {
        if (bookingId <= 0) return false;
        bookingDAO.delete(bookingId);
        return true;
    }
}
