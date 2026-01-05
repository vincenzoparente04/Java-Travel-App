package persistance.dao.booking;

import domain.Booking;

import java.time.LocalDate;
import java.util.List;

public interface BookingDAO {
    void addBooking(String userUsername, long productId, LocalDate date);
    List<Booking> getByUsername(String username);
    void delete(long bookingId);
}
