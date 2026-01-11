package persistance.dao.schedule;

import domain.AbstractSchedule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAOPostgres implements ScheduleDAO {
    private final Connection connection;

    public ScheduleDAOPostgres(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<AbstractSchedule> getAllSchedules(String userID) {

        List<AbstractSchedule> schedules = new ArrayList<>();

        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT * FROM schedule Where userID = ?"
            );
            stmt.setString(1, userID);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                schedules.add(new AbstractSchedule(
                        rs.getInt("id"),
                        rs.getString("scheduleTitle"),
                        rs.getObject("startTime", LocalDate.class),
                        rs.getObject("endTime", LocalDate.class),
                        rs.getString("scheduleDescription"),
                        rs.getString("userID")
                ));
            }

        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return schedules;
    }

    @Override
    public AbstractSchedule getScheduleById(int id) {
        AbstractSchedule schedule = null;

        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT * FROM schedule WHERE id = ?"
            );
            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                schedule = new AbstractSchedule(
                        rs.getInt("id"),
                        rs.getString("scheduleTitle"),
                        rs.getObject("startTime", LocalDate.class),
                        rs.getObject("endTime", LocalDate.class),
                        rs.getString("scheduleDescription"),
                        rs.getString("userID")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return schedule;
    }

    @Override
    public void addSchedule(AbstractSchedule schedule) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "INSERT INTO schedule (scheduleTitle, startTime, endTime, scheduleDescription, userID) VALUES (?, ?, ?, ?, ?)", java.sql.Statement.RETURN_GENERATED_KEYS
            );
            stmt.setString(1, schedule.getScheduleName());
            stmt.setObject(2, schedule.getStartTime());
            stmt.setObject(3, schedule.getEndTime());
            stmt.setString(4, schedule.getScheduleDescription());
            stmt.setString(5, schedule.getUserID());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        schedule.setID(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }


    }

    @Override
    public void updateSchedule(AbstractSchedule schedule) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "UPDATE schedule SET scheduleTitle=?, scheduleDescription=?, startTime=?, endTime=? WHERE id=? and userID=?"
            );
            stmt.setString(1, schedule.getScheduleName());
            stmt.setString(2, schedule.getScheduleDescription());
            stmt.setObject(3, schedule.getStartTime());
            stmt.setObject(4, schedule.getEndTime());
            stmt.setInt(5, schedule.getID());
            stmt.setString(6, schedule.getUserID());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteSchedule(int id) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                    "DELETE FROM schedule WHERE id=?"
            );
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
