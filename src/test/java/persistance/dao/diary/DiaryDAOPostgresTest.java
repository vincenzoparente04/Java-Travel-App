package persistance.dao.diary;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import domain.AbstractDiary;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration test: requires the docker-compose Postgres on localhost:5441
 * (docker compose up postgres-db). Never points at a remote database.
 */
@Tag("integration")
public class DiaryDAOPostgresTest {

    private static HikariDataSource dataSource;
    private static DiaryDAO diaryDAO;

    @BeforeAll
    static void setUp() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(System.getenv().getOrDefault("TEST_DB_URL", "jdbc:postgresql://localhost:5441/sealytravel"));
        config.setUsername(System.getenv().getOrDefault("TEST_DB_USER", "postgres"));
        config.setPassword(System.getenv().getOrDefault("TEST_DB_PASSWORD", "postgres"));
        config.setMaximumPoolSize(2);
        dataSource = new HikariDataSource(config);
        diaryDAO = new DiaryDAOPostgres(dataSource);
    }

    @AfterAll
    static void tearDown() {
        dataSource.close();
    }

    @Test
    @DisplayName("Test adding and finding diary")
    public void testInsertAndFindDiary() {
        AbstractDiary testDiary = new AbstractDiary("Test Diary", "This is a test diary content.", java.time.LocalDate.now(), java.time.LocalDate.now(), "testUser");
        diaryDAO.addDiary(testDiary);
        AbstractDiary fetchedDiary = diaryDAO.getDiaryById(testDiary.getId(), "testUser");

        assertNotNull(fetchedDiary, "Fetched diary should not be null");
        assertEquals(testDiary.getDiaryTitle(), fetchedDiary.getDiaryTitle(), "Diary titles should match");
        assertEquals(testDiary.getDiaryContent(), fetchedDiary.getDiaryContent(), "Diary contents should match");

        diaryDAO.deleteDiary(testDiary.getId(), "testUser");
    }

    @Test
    @DisplayName("Test adding a diary")
    public void testAddDiary() {
        AbstractDiary testDiary = new AbstractDiary("Test Diary", "This is a test diary content.", java.time.LocalDate.now(), java.time.LocalDate.now(), "testUser");
        diaryDAO.addDiary(testDiary);
        assertTrue(testDiary.getId() > 0, "Diary ID should be set after insertion");
        diaryDAO.deleteDiary(testDiary.getId(), "testUser");
    }

    @Test
    @DisplayName("Test updating a diary")
    public void testUpdateDiary() {
        AbstractDiary testDiary = new AbstractDiary("Test Diary", "This is a test diary content.", java.time.LocalDate.now(), java.time.LocalDate.now(), "testUser");
        diaryDAO.addDiary(testDiary);
        testDiary.setDiaryContent("Updated content");
        diaryDAO.updateDiary(testDiary);

        AbstractDiary updated = diaryDAO.getDiaryById(testDiary.getId(), "testUser");
        assertEquals("Updated content", updated.getDiaryContent(), "Diary content should be updated");
        diaryDAO.deleteDiary(testDiary.getId(), "testUser");
    }
}
