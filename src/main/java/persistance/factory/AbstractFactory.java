package persistance.factory;

import persistance.dao.diary.DiaryDAO;
import persistance.dao.user.UserDAO;
import persistance.dao.schedule.ScheduleDAO;

public abstract class AbstractFactory {

    public static AbstractFactory getInstance() {
        return new PostgresFactory();
    }

    public abstract UserDAO getUserDAO();

    public abstract ScheduleDAO getScheduleDAO();

    public abstract DiaryDAO getDiaryDAO();
}
