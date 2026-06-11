package ui.diary;

import domain.AbstractDiary;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import sealytravel.Session;
import services.DiaryService;
import ui.Navigator;
import ui.Navigator.View;
import ui.util.Async;

import java.util.List;

public class DiaryPageController {

    @FXML private FlowPane diariesContainer;

    private final Session session;
    private final DiaryService diaryService;
    private final Navigator navigator;

    public DiaryPageController(Session session, DiaryService diaryService, Navigator navigator) {
        this.session = session;
        this.diaryService = diaryService;
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        drawDiaries();
    }

    @FXML
    private void handleNewDiary() {
        CreateDiaryController controller = navigator.openModal(View.DIARY_CREATE, "New Diary", c -> {
        });
        if (controller.isCreated()) {
            drawDiaries();
        }
    }

    public void drawDiaries() {
        String username = session.getUsername();
        Async.run(() -> diaryService.getAllDiaries(username), diaries -> {
            diariesContainer.getChildren().clear();
            if (diaries.isEmpty()) {
                Label empty = new Label("No diaries yet — capture your first travel memory!");
                empty.getStyleClass().add("empty-state");
                diariesContainer.getChildren().add(empty);
                return;
            }
            for (AbstractDiary d : diaries) {
                Navigator.ViewHandle<DiaryCardController> handle = navigator.load(View.DIARY_CARD);
                handle.controller().setParentController(this);
                handle.controller().setData(d);
                diariesContainer.getChildren().add(handle.root());
            }
        });
    }
}
