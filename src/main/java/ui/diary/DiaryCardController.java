package ui.diary;

import domain.AbstractDiary;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import sealytravel.Session;
import services.DiaryService;
import ui.Navigator;
import ui.Navigator.View;
import ui.util.Alerts;

public class DiaryCardController {

    @FXML private StackPane cardRoot;
    @FXML private HBox actionOverlay;
    @FXML private Label diaryTitleLabel;
    @FXML private Label diaryDateLabel;

    private final Session session;
    private final DiaryService diaryService;
    private final Navigator navigator;

    private AbstractDiary diary;
    private DiaryPageController parentController;

    public DiaryCardController(Session session, DiaryService diaryService, Navigator navigator) {
        this.session = session;
        this.diaryService = diaryService;
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        cardRoot.setOnMouseEntered(e -> actionOverlay.setVisible(true));
        cardRoot.setOnMouseExited(e -> actionOverlay.setVisible(false));
    }

    public void setParentController(DiaryPageController parent) {
        this.parentController = parent;
    }

    public void setData(AbstractDiary diary) {
        diaryTitleLabel.setText(diary.getDiaryTitle());
        diaryDateLabel.setText(diary.getLastModifiedDate().toString());
        this.diary = diary;
    }

    @FXML
    private void openDiary() {
        navigator.openModal(View.DIARY_READ, diary.getDiaryTitle(),
                (DiaryReadController c) -> c.setDiary(diary));
    }

    @FXML
    private void handleEdit() {
        navigator.openModal(View.DIARY_MODIFY, "Edit Diary",
                (DiaryModifyController c) -> c.setDiary(diary));
        parentController.drawDiaries();
    }

    @FXML
    private void handleDelete() {
        if (!Alerts.confirm("Delete diary", "Delete \"" + diary.getDiaryTitle() + "\"? This cannot be undone.")) {
            return;
        }
        diaryService.deleteDiary(diary.getId(), session.getUsername());
        parentController.drawDiaries();
    }
}
