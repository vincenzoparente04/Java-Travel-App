package services;

import domain.AbstractDiary;
import persistance.dao.diary.DiaryDAO;

import java.util.List;

public class DiaryService {

    private final DiaryDAO diaryDAO;

    public DiaryService(DiaryDAO diaryDAO) {
        this.diaryDAO = diaryDAO;
    }

    public List<AbstractDiary> getAllDiaries(String userID) {
        return diaryDAO.getAllDiaries(userID);
    }

    public AbstractDiary getDiaryById(int id, String userID) {
        return diaryDAO.getDiaryById(id, userID);
    }

    public void addDiary(AbstractDiary diary) {
        diaryDAO.addDiary(diary);
    }

    public void updateDiary(AbstractDiary diary) {
        diaryDAO.updateDiary(diary);
    }

    public void deleteDiary(int id, String userID) {
        diaryDAO.deleteDiary(id, userID);
    }
}
