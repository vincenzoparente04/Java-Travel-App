package persistance.dao.diary;

import domain.AbstractDiary;

import java.util.List;

public interface DiaryDAO {
    List<AbstractDiary> getAllDiaries(String userID);
    AbstractDiary getDiaryById(int id, String userID);
    void addDiary(AbstractDiary diary);
    void updateDiary(AbstractDiary diary);
    void deleteDiary(int id, String userID);

}
