package services;

import domain.AbstractSchedule;
import persistance.dao.schedule.ScheduleDAO;
import persistance.factory.AbstractFactory;
import domain.AbstractUser;

import java.util.List;

public class ScheduleManager {

    private static volatile ScheduleManager instance;

    private final ScheduleDAO scheduleDAO;

    private ScheduleManager() {
        AbstractFactory f = AbstractFactory.getInstance();
        this.scheduleDAO = f.getScheduleDAO();
    }

    public static ScheduleManager getInstance() {
        if (instance == null) {
            synchronized (ScheduleManager.class) {
                if (instance == null) {
                    instance = new ScheduleManager();
                }
            }
        }
        return instance;
    }

    public List<AbstractSchedule> getAllSchedules(String userID) {
        return scheduleDAO.getAllSchedules(userID);
    };
    public AbstractSchedule getScheduleById(int id) {
        return scheduleDAO.getScheduleById(id);
    };
    public void addSchedule(AbstractSchedule schedule) {
        scheduleDAO.addSchedule(schedule);
    };
    public void updateSchedule(AbstractSchedule schedule) {
        scheduleDAO.updateSchedule(schedule);
    };
    public void deleteSchedule(int id) {
        scheduleDAO.deleteSchedule(id);
    };
}
