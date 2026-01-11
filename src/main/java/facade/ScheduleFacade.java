package facade;

import domain.AbstractSchedule;
import domain.AbstractUser;
import services.ScheduleManager;

import java.util.List;

public class ScheduleFacade {

    private static volatile ScheduleFacade instance;

    private final ScheduleManager scheduleManager;
    private AbstractUser currentUser;

    private ScheduleFacade() {
        this.scheduleManager = ScheduleManager.getInstance();
    }

    public static ScheduleFacade getInstance() {
        if (instance == null) {
            synchronized (ScheduleFacade.class) {
                if (instance == null) {
                    instance = new ScheduleFacade();
                }
            }
        }
        return instance;
    }

    public List<AbstractSchedule> getAllSchedules(String userID) {
        return scheduleManager.getAllSchedules(userID);
    };

    public AbstractSchedule getScheduleById(int id) {
        return scheduleManager.getScheduleById(id);
    };

    public void addSchedule(AbstractSchedule schedule) {
        scheduleManager.addSchedule(schedule);
    };

    public void updateSchedule(AbstractSchedule schedule) {
        scheduleManager.updateSchedule(schedule);
    };
    public void deleteSchedule(int id) {
        scheduleManager.deleteSchedule(id);
    };
}
