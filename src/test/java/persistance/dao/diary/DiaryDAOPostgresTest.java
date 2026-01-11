package persistance.dao.diary;

import domain.AbstractDiary;
import org.junit.jupiter.api.*;
import persistance.factory.PostgresFactory;
import services.DiaryManager;

import static org.junit.jupiter.api.Assertions.*;

public class DiaryDAOPostgresTest {
    private DiaryManager diaryManager = DiaryManager.getInstance();;
    private AbstractDiary testDiary;
    private PostgresFactory factory;

    @Test
    @DisplayName("Test adding and finding diary")
    public void testInsertAndFindDiary() {
        this.testDiary = new AbstractDiary("Test Diary", "This is a test diary content.", java.time.LocalDate.now(), java.time.LocalDate.now(), "testUser");
        diaryManager.addDiary(testDiary);
        AbstractDiary fetchedDiary = diaryManager.getDiaryById(testDiary.getId(), "testUser");

        assertNotNull(fetchedDiary, "Fetched diary should not be null");
        assertEquals(testDiary.getDiaryTitle(), fetchedDiary.getDiaryTitle(), "Diary titles should match");
        assertEquals(testDiary.getDiaryContent(), fetchedDiary.getDiaryContent(), "Diary contents should match");

        diaryManager.deleteDiary(testDiary.getId(), "testUser");
    }

    @Test
    @DisplayName("Test adding a diary")
    public void testAddDiary() {
        this.testDiary = new AbstractDiary("Test Diary", "This is a test diary content.", java.time.LocalDate.now(), java.time.LocalDate.now(), "testUser");
        diaryManager.addDiary(testDiary);
        assertTrue(testDiary.getId() > 0, "Diary ID should be set after insertion");
        diaryManager.deleteDiary(testDiary.getId(), "testUser");
    }

    @Test
    @DisplayName("Test updating a diary")
    public void testUpdateDiary() {
        this.testDiary = new AbstractDiary("Test Diary", "This is a test diary content.", java.time.LocalDate.now(), java.time.LocalDate.now(), "testUser");
        diaryManager.addDiary(testDiary);
        testDiary.setDiaryContent("Updated content");
        diaryManager.updateDiary(testDiary);

        AbstractDiary updated = diaryManager.getDiaryById(testDiary.getId(), "testUser");
        assertEquals("Updated content", updated.getDiaryContent(), "Diary content should be updated");
        diaryManager.deleteDiary(testDiary.getId(), "testUser");
    }
}
