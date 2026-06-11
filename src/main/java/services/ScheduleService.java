package services;

import domain.AbstractSchedule;
import persistance.dao.schedule.ScheduleDAO;

import java.util.List;

public class ScheduleService {

    private final ScheduleDAO scheduleDAO;

    public ScheduleService(ScheduleDAO scheduleDAO) {
        this.scheduleDAO = scheduleDAO;
    }

    public List<AbstractSchedule> getAllSchedules(String userID) {
        return scheduleDAO.getAllSchedules(userID);
    }

    public AbstractSchedule getScheduleById(int id) {
        return scheduleDAO.getScheduleById(id);
    }

    public void addSchedule(AbstractSchedule schedule) {
        scheduleDAO.addSchedule(schedule);
    }

    public void updateSchedule(AbstractSchedule schedule) {
        scheduleDAO.updateSchedule(schedule);
    }

    public void deleteSchedule(int id) {
        scheduleDAO.deleteSchedule(id);
    }
}
