package facade;

import domain.AbstractDiary;
import domain.AbstractSchedule;
import domain.AbstractUser;
import services.DiaryManager;
import services.ScheduleManager;

import java.util.List;

public class DiaryFacade {
    private static volatile DiaryFacade instance;

    private final DiaryManager diaryManager;

    private DiaryFacade() {
        this.diaryManager = DiaryManager.getInstance();
    }

    public static DiaryFacade getInstance() {
        if (instance == null) {
            synchronized (DiaryFacade.class) {
                if (instance == null) {
                    instance = new DiaryFacade();
                }
            }
        }
        return instance;
    }

    public List<AbstractDiary> getAllDiaries(String userID) {
        return diaryManager.getAllDiaries(userID);
    };
    public AbstractDiary getDiaryById(int id, String userID) {
        return diaryManager.getDiaryById(id, userID);
    };
    public void addDiary(AbstractDiary diary) {
        diaryManager.addDiary(diary);
    };
    public void updateDiary(AbstractDiary diary) {
        diaryManager.updateDiary(diary);
    };
    public void deleteDiary(int id, String userID) {
        diaryManager.deleteDiary(id, userID);
    };

}
