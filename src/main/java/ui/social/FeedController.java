package ui.social;

import domain.Post;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import org.kordamp.ikonli.javafx.FontIcon;
import sealytravel.Session;
import services.FeedService;
import ui.util.Alerts;
import ui.util.Async;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FeedController {

    private static final DateTimeFormatter OLD_POST_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy");

    @FXML private TextArea postArea;
    @FXML private Label charCountLabel;
    @FXML private Label statusLabel;
    @FXML private ListView<Post> feedList;

    private final Session session;
    private final FeedService feedService;

    public FeedController(Session session, FeedService feedService) {
        this.session = session;
        this.feedService = feedService;
    }

    @FXML
    public void initialize() {
        feedList.setCellFactory(lv -> new PostCell());
        postArea.textProperty().addListener((obs, old, text) ->
                charCountLabel.setText(text.length() + " / " + FeedService.MAX_POST_LENGTH));
        refresh();
    }

    @FXML
    private void handlePost() {
        String author = session.getUsername();
        String content = postArea.getText();

        Async.run(() -> feedService.createPost(author, content), error -> {
            if (error != null) {
                statusLabel.setText(error);
                return;
            }
            postArea.clear();
            statusLabel.setText("");
            refresh();
        });
    }

    private void refresh() {
        String username = session.getUsername();
        Async.run(() -> feedService.getFeed(username),
                posts -> feedList.getItems().setAll(posts));
    }

    private class PostCell extends ListCell<Post> {
        @Override
        protected void updateItem(Post post, boolean empty) {
            super.updateItem(post, empty);
            setText(null);
            if (empty || post == null) {
                setGraphic(null);
                return;
            }

            String author = post.getAuthor();

            Circle circle = new Circle(16);
            circle.getStyleClass().add("avatar-circle");
            Label initial = new Label(author.substring(0, 1).toUpperCase());
            initial.getStyleClass().add("avatar-letter");
            StackPane avatar = new StackPane(circle, initial);

            Label name = new Label(author);
            name.getStyleClass().add("card-title");
            Label when = new Label(relativeTime(post.getCreatedAt()));
            when.getStyleClass().add("muted");
            VBox heading = new VBox(1, name, when);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox header = new HBox(10, avatar, heading, spacer);
            header.setAlignment(Pos.CENTER_LEFT);

            if (author.equals(session.getUsername())) {
                Button delete = new Button();
                delete.setGraphic(new FontIcon("fas-trash"));
                delete.getStyleClass().add("danger-button");
                delete.setOnAction(e -> deletePost(post));
                header.getChildren().add(delete);
            }

            Label content = new Label(post.getContent());
            content.setWrapText(true);
            content.setMaxWidth(560);

            Button like = new Button(String.valueOf(post.getLikeCount()));
            like.setGraphic(new FontIcon(post.isLikedByMe() ? "fas-heart" : "far-heart"));
            like.getStyleClass().add("like-button");
            if (post.isLikedByMe()) {
                like.getStyleClass().add("liked");
            }
            like.setOnAction(e -> toggleLike(post));

            VBox card = new VBox(8, header, content, like);
            card.getStyleClass().add("card");
            card.setPadding(new javafx.geometry.Insets(14));

            HBox row = new HBox(card);
            HBox.setHgrow(card, Priority.ALWAYS);
            row.setPadding(new javafx.geometry.Insets(4, 8, 4, 8));
            setGraphic(row);
        }
    }

    private void toggleLike(Post post) {
        String username = session.getUsername();
        Async.run(() -> {
            feedService.toggleLike(post, username);
            return null;
        }, ignored -> feedList.refresh());
    }

    private void deletePost(Post post) {
        if (!Alerts.confirm("Delete post", "Delete this post? This cannot be undone.")) {
            return;
        }
        String username = session.getUsername();
        Async.run(() -> {
            feedService.deleteOwn(post.getId(), username);
            return null;
        }, ignored -> refresh());
    }

    private static String relativeTime(LocalDateTime time) {
        if (time == null) return "";
        Duration elapsed = Duration.between(time, LocalDateTime.now());
        long minutes = elapsed.toMinutes();
        if (minutes < 1) return "just now";
        if (minutes < 60) return minutes + "m ago";
        long hours = elapsed.toHours();
        if (hours < 24) return hours + "h ago";
        long days = elapsed.toDays();
        if (days < 7) return days + "d ago";
        return time.format(OLD_POST_FORMAT);
    }
}
