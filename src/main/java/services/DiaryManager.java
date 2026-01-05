package services;

import domain.AbstractDiary;
import domain.AbstractSchedule;
import persistance.dao.diary.DiaryDAO;
import persistance.dao.schedule.ScheduleDAO;
import persistance.factory.AbstractFactory;

import java.util.List;

public class DiaryManager {

    private static volatile DiaryManager instance;
    private final DiaryDAO diaryDAO;

    private DiaryManager() {
        AbstractFactory f = AbstractFactory.getInstance();
        this.diaryDAO = f.getDiaryDAO();
    }

    public static DiaryManager getInstance() {
        if (instance == null) {
            synchronized (DiaryManager.class) {
                if (instance == null) {
                    instance = new DiaryManager();
                }
            }
        }
        return instance;
    }

    public List<AbstractDiary> getAllDiaries(String userID) {
        return diaryDAO.getAllDiaries(userID);
    };
    public AbstractDiary getDiaryById(int id, String userID) {
        return diaryDAO.getDiaryById(id, userID);
    };
    public void addDiary(AbstractDiary diary) {
        diaryDAO.addDiary(diary);
    };
    public void updateDiary(AbstractDiary diary) {
        diaryDAO.updateDiary(diary);
    };
    public void deleteDiary(int id, String userID) {
        diaryDAO.deleteDiary(id, userID);
    };
}
