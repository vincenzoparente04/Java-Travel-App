package persistance.dao.schedule;

import domain.AbstractSchedule;
import domain.AbstractSchedule;
import org.junit.jupiter.api.*;
import persistance.factory.PostgresFactory;
import services.ScheduleManager;
import services.ScheduleManager;

import static org.junit.jupiter.api.Assertions.*;

public class ScheduleDAOPostgresTest {
    private ScheduleManager scheduleManager = ScheduleManager.getInstance();

    @Test
    @DisplayName("Test adding and finding schedule")
    public void testInsertAndFindSchedule() {
        AbstractSchedule testSchedule = new AbstractSchedule("Test Schedule", java.time.LocalDate.now(), java.time.LocalDate.of(2026, 11, 2), "This is a test Schedule content.", "testUser");
        scheduleManager.addSchedule(testSchedule);
        AbstractSchedule fetchedSchedule = scheduleManager.getScheduleById(testSchedule.getID());

        assertNotNull(fetchedSchedule, "Fetched Schedule should not be null");
        assertEquals(testSchedule.getScheduleName(), fetchedSchedule.getScheduleName(), "Schedule titles should match");
        assertEquals(testSchedule.getScheduleDescription(), fetchedSchedule.getScheduleDescription(), "Schedule contents should match");

        scheduleManager.deleteSchedule(testSchedule.getID());
    }

    @Test
    @DisplayName("Test adding a Schedule")
    public void testAddSchedule() {
        AbstractSchedule testSchedule = new AbstractSchedule("Test Schedule", java.time.LocalDate.now(), java.time.LocalDate.of(2026, 11, 2), "This is a test Schedule content.", "testUser");
        scheduleManager.addSchedule(testSchedule);
        assertTrue(testSchedule.getID() > 0, "Schedule ID should be set after insertion");
        scheduleManager.deleteSchedule(testSchedule.getID());
    }

    @Test
    @DisplayName("Test updating a Schedule")
    public void testUpdateSchedule() {
        AbstractSchedule testSchedule = new AbstractSchedule("Test Schedule", java.time.LocalDate.now(), java.time.LocalDate.of(2026, 11, 2), "This is a test Schedule content.", "testUser");
        scheduleManager.addSchedule(testSchedule);
        testSchedule.setScheduleDescription("Updated content");
        scheduleManager.updateSchedule(testSchedule);

        AbstractSchedule updated = scheduleManager.getScheduleById(testSchedule.getID());
        assertEquals("Updated content", updated.getScheduleDescription(), "Schedule content should be updated");
        scheduleManager.deleteSchedule(testSchedule.getID());
    }
}
