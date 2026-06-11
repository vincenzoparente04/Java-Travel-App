package persistance.dao.booking;

import domain.Booking;
import domain.CartItem;

import java.util.List;

public interface BookingDAO {
    /** Inserts all cart items as bookings in a single transaction (all-or-nothing). */
    void addBookings(String userUsername, List<CartItem> items);
    List<Booking> getByUsername(String username);
    void delete(long bookingId);
}
