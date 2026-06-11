package persistance.dao.schedule;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import domain.AbstractSchedule;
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
public class ScheduleDAOPostgresTest {

    private static HikariDataSource dataSource;
    private static ScheduleDAO scheduleDAO;

    @BeforeAll
    static void setUp() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(System.getenv().getOrDefault("TEST_DB_URL", "jdbc:postgresql://localhost:5441/sealytravel"));
        config.setUsername(System.getenv().getOrDefault("TEST_DB_USER", "postgres"));
        config.setPassword(System.getenv().getOrDefault("TEST_DB_PASSWORD", "postgres"));
        config.setMaximumPoolSize(2);
        dataSource = new HikariDataSource(config);
        scheduleDAO = new ScheduleDAOPostgres(dataSource);
    }

    @AfterAll
    static void tearDown() {
        dataSource.close();
    }

    @Test
    @DisplayName("Test adding and finding schedule")
    public void testInsertAndFindSchedule() {
        AbstractSchedule testSchedule = new AbstractSchedule("Test Schedule", java.time.LocalDate.now(), java.time.LocalDate.of(2026, 11, 2), "This is a test Schedule content.", "testUser");
        scheduleDAO.addSchedule(testSchedule);
        AbstractSchedule fetchedSchedule = scheduleDAO.getScheduleById(testSchedule.getID());

        assertNotNull(fetchedSchedule, "Fetched Schedule should not be null");
        assertEquals(testSchedule.getScheduleName(), fetchedSchedule.getScheduleName(), "Schedule titles should match");
        assertEquals(testSchedule.getScheduleDescription(), fetchedSchedule.getScheduleDescription(), "Schedule contents should match");

        scheduleDAO.deleteSchedule(testSchedule.getID());
    }

    @Test
    @DisplayName("Test adding a Schedule")
    public void testAddSchedule() {
        AbstractSchedule testSchedule = new AbstractSchedule("Test Schedule", java.time.LocalDate.now(), java.time.LocalDate.of(2026, 11, 2), "This is a test Schedule content.", "testUser");
        scheduleDAO.addSchedule(testSchedule);
        assertTrue(testSchedule.getID() > 0, "Schedule ID should be set after insertion");
        scheduleDAO.deleteSchedule(testSchedule.getID());
    }

    @Test
    @DisplayName("Test updating a Schedule")
    public void testUpdateSchedule() {
        AbstractSchedule testSchedule = new AbstractSchedule("Test Schedule", java.time.LocalDate.now(), java.time.LocalDate.of(2026, 11, 2), "This is a test Schedule content.", "testUser");
        scheduleDAO.addSchedule(testSchedule);
        testSchedule.setScheduleDescription("Updated content");
        scheduleDAO.updateSchedule(testSchedule);

        AbstractSchedule updated = scheduleDAO.getScheduleById(testSchedule.getID());
        assertEquals("Updated content", updated.getScheduleDescription(), "Schedule content should be updated");
        scheduleDAO.deleteSchedule(testSchedule.getID());
    }
}
