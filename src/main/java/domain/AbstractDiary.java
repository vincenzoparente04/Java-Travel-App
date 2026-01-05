package domain;

import java.time.LocalDate;

public class AbstractDiary {
    private int id;
    private String diaryTitle;
    private String diaryContent;
    private LocalDate initialDate;
    private LocalDate lastModifiedDate;
    private String userID;

    public void setDiaryContent(String diaryContent) {
        this.diaryContent = diaryContent;
    }

    public int getId() {
        return id;
    }

    public void setID(int id) {
        this.id = id;
    }

    public String getDiaryTitle() {
        return diaryTitle;
    }

    public String getDiaryContent() {
        return diaryContent;
    }

    public LocalDate getLastModifiedDate() {
        return lastModifiedDate;
    }

    public LocalDate getInitialDate() {
        return initialDate;
    }

    public String getUserID() {
        return userID;
    }

    public AbstractDiary(String diaryTitle, String diaryContent, LocalDate initialDate, LocalDate lastModifiedDate, String userID) {
        this.diaryTitle = diaryTitle;
        this.diaryContent = diaryContent;
        this.initialDate = initialDate;
        this.lastModifiedDate = lastModifiedDate;
        this.userID = userID;
    }

    public AbstractDiary(int id, String diaryTitle, String diaryContent, LocalDate initialDate, LocalDate lastModifiedDate, String userID) {
        this.id = id;
        this.diaryTitle = diaryTitle;
        this.diaryContent = diaryContent;
        this.initialDate = initialDate;
        this.lastModifiedDate = lastModifiedDate;
        this.userID = userID;
    }
}
