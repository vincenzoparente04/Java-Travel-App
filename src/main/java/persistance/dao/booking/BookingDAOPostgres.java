package persistance.dao.booking;

import domain.Booking;
import domain.CartItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistance.DataAccessException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookingDAOPostgres implements BookingDAO {

    private static final Logger log = LoggerFactory.getLogger(BookingDAOPostgres.class);

    private final DataSource dataSource;

    public BookingDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void addBookings(String userUsername, List<CartItem> items) {
        String sql = "INSERT INTO bookings (user_username, product_id, booking_date) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (CartItem item : items) {
                    for (int i = 0; i < item.getQuantity(); i++) {
                        stmt.setString(1, userUsername);
                        stmt.setLong(2, item.getProductId());
                        stmt.setDate(3, Date.valueOf(item.getBookingDate()));
                        stmt.addBatch();
                    }
                }
                stmt.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            log.error("Checkout failed for {}", userUsername, e);
            throw new DataAccessException("Checkout failed for " + userUsername, e);
        }
    }

    @Override
    public List<Booking> getByUsername(String username) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT id, user_username, product_id, booking_date FROM bookings WHERE user_username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Booking(
                            rs.getLong("id"),
                            rs.getString("user_username"),
                            rs.getLong("product_id"),
                            rs.getDate("booking_date").toLocalDate()
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load bookings for {}", username, e);
            throw new DataAccessException("Failed to load bookings for " + username, e);
        }
        return list;
    }

    @Override
    public void delete(long bookingId) {
        String sql = "DELETE FROM bookings WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, bookingId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to delete booking {}", bookingId, e);
            throw new DataAccessException("Failed to delete booking " + bookingId, e);
        }
    }
}
