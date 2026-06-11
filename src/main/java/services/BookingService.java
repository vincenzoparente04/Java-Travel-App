package services;

import domain.Booking;
import domain.CartItem;
import persistance.dao.booking.BookingDAO;

import java.util.Collections;
import java.util.List;

public class BookingService {

    private final BookingDAO bookingDAO;

    public BookingService(BookingDAO bookingDAO) {
        this.bookingDAO = bookingDAO;
    }

    public boolean checkout(String username, List<CartItem> cart) {
        if (username == null || username.isBlank()) return false;
        if (cart == null || cart.isEmpty()) return false;

        for (CartItem item : cart) {
            if (item.getBookingDate() == null) return false;
        }

        bookingDAO.addBookings(username, cart);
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
