package domain;

import java.time.LocalDate;

public class AbstractSchedule {
    private int id;
    private String scheduleName;
    private LocalDate startTime;
    private LocalDate endTime;
    private String scheduleDescription;
    private String userID;

    public int getID() {
        return id;
    }

    public String getUserID() {
        return userID;
    }

    public String getScheduleDescription() {
        return scheduleDescription;
    }

    public String getScheduleName() {
        return scheduleName;
    }

    public LocalDate getStartTime() {
        return startTime;
    }

    public LocalDate getEndTime() {
        return endTime;
    }

    public void setID(int id) {
        this.id = id;
    }

    public AbstractSchedule(String scheduleName, LocalDate startTime, LocalDate endTime, String scheduleDescription, String userID) {
        this.userID = userID;
        this.scheduleName = scheduleName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.scheduleDescription = scheduleDescription;
    }

    public AbstractSchedule(int id, String scheduleName, LocalDate startTime, LocalDate endTime, String scheduleDescription, String userID) {
        this.id = id;
        this.userID = userID;
        this.scheduleName = scheduleName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.scheduleDescription = scheduleDescription;
    }

    public void setScheduleDescription(String scheduleDescription) {
        this.scheduleDescription = scheduleDescription;
    }

    public void setScheduleName(String scheduleName) {
        this.scheduleName = scheduleName;
    }
}
