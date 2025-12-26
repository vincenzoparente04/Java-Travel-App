package persistance.dao.schedule;

import domain.AbstractSchedule;

import java.util.List;

public interface ScheduleDAO {
    List<AbstractSchedule> getAllSchedules(String userID);
    AbstractSchedule getScheduleById(int id);
    void addSchedule(AbstractSchedule schedule);
    void updateSchedule(AbstractSchedule schedule);
    void deleteSchedule(int id);
}
