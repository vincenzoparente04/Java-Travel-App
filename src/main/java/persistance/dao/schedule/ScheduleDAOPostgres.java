package persistance.dao.schedule;

import domain.AbstractSchedule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import persistance.DataAccessException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAOPostgres implements ScheduleDAO {

    private static final Logger log = LoggerFactory.getLogger(ScheduleDAOPostgres.class);

    private final DataSource dataSource;

    public ScheduleDAOPostgres(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static AbstractSchedule mapRow(ResultSet rs) throws SQLException {
        return new AbstractSchedule(
                rs.getInt("id"),
                rs.getString("scheduleTitle"),
                rs.getObject("startTime", LocalDate.class),
                rs.getObject("endTime", LocalDate.class),
                rs.getString("scheduleDescription"),
                rs.getString("userID")
        );
    }

    @Override
    public List<AbstractSchedule> getAllSchedules(String userID) {
        List<AbstractSchedule> schedules = new ArrayList<>();
        String sql = "SELECT * FROM schedule WHERE userID = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userID);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to load schedules for {}", userID, e);
            throw new DataAccessException("Failed to load schedules for " + userID, e);
        }
        return schedules;
    }

    @Override
    public AbstractSchedule getScheduleById(int id) {
        String sql = "SELECT * FROM schedule WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            log.error("Failed to load schedule {}", id, e);
            throw new DataAccessException("Failed to load schedule " + id, e);
        }
    }

    @Override
    public void addSchedule(AbstractSchedule schedule) {
        String sql = "INSERT INTO schedule (scheduleTitle, startTime, endTime, scheduleDescription, userID) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, schedule.getScheduleName());
            stmt.setObject(2, schedule.getStartTime());
            stmt.setObject(3, schedule.getEndTime());
            stmt.setString(4, schedule.getScheduleDescription());
            stmt.setString(5, schedule.getUserID());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    schedule.setID(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to insert schedule for {}", schedule.getUserID(), e);
            throw new DataAccessException("Failed to insert schedule", e);
        }
    }

    @Override
    public void updateSchedule(AbstractSchedule schedule) {
        String sql = "UPDATE schedule SET scheduleTitle = ?, scheduleDescription = ?, startTime = ?, endTime = ? WHERE id = ? AND userID = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, schedule.getScheduleName());
            stmt.setString(2, schedule.getScheduleDescription());
            stmt.setObject(3, schedule.getStartTime());
            stmt.setObject(4, schedule.getEndTime());
            stmt.setInt(5, schedule.getID());
            stmt.setString(6, schedule.getUserID());
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to update schedule {}", schedule.getID(), e);
            throw new DataAccessException("Failed to update schedule " + schedule.getID(), e);
        }
    }

    @Override
    public void deleteSchedule(int id) {
        String sql = "DELETE FROM schedule WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to delete schedule {}", id, e);
            throw new DataAccessException("Failed to delete schedule " + id, e);
        }
    }
}
