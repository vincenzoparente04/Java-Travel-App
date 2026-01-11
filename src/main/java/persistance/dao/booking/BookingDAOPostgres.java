package persistance.dao.booking;

import domain.Booking;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingDAOPostgres implements BookingDAO {

    private final Connection connection;

    public BookingDAOPostgres(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void addBooking(String userUsername, long productId, LocalDate date) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "INSERT INTO bookings (user_username, product_id, booking_date) VALUES (?, ?, ?)"
            );
            stmt.setString(1, userUsername);
            stmt.setLong(2, productId);
            stmt.setDate(3, Date.valueOf(date));
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Booking> getByUsername(String username) {
        List<Booking> list = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT id, user_username, product_id, booking_date FROM bookings WHERE user_username = ?"
            );
            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Booking(
                        rs.getLong("id"),
                        rs.getString("user_username"),
                        rs.getLong("product_id"),
                        rs.getDate("booking_date").toLocalDate()
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void delete(long bookingId) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "DELETE FROM bookings WHERE id = ?"
            );
            stmt.setLong(1, bookingId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
