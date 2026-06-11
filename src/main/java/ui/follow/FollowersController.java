package ui.follow;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import sealytravel.Session;
import services.SocialService;
import ui.util.Async;

import java.util.ArrayList;
import java.util.List;

public class FollowersController {

    public static class UserRow {
        private final String username;
        private final String status;

        public UserRow(String username, String status) {
            this.username = username;
            this.status = status;
        }

        public String getUsername() { return username; }
        public String getStatus() { return status; }
    }

    @FXML private TextField searchField;
    @FXML private Label messageLabel;

    @FXML private TableView<UserRow> resultsTable;
    @FXML private TableColumn<UserRow, String> usernameCol;
    @FXML private TableColumn<UserRow, String> statusCol;

    @FXML private ListView<String> followingList;
    @FXML private ListView<String> followersList;

    private final Session session;
    private final SocialService socialService;

    public FollowersController(Session session, SocialService socialService) {
        this.session = session;
        this.socialService = socialService;
    }

    @FXML
    public void initialize() {
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        refreshLists(null);
    }

    @FXML
    private void search() {
        String q = searchField.getText();
        if (q == null || q.trim().isEmpty()) {
            messageLabel.setText("Insert a username to search.");
            resultsTable.setItems(FXCollections.observableArrayList());
            return;
        }

        String me = session.getUsername();
        Async.run(() -> {
            List<UserRow> rows = new ArrayList<>();
            for (String u : socialService.searchUsers(q)) {
                boolean following = socialService.isFollowing(me, u);
                rows.add(new UserRow(u, following ? "Following" : "Not following"));
            }
            return rows;
        }, rows -> {
            if (rows.isEmpty()) {
                messageLabel.setText("No users found.");
            } else {
                messageLabel.setText("Found " + rows.size() + " user(s).");
            }
            resultsTable.setItems(FXCollections.observableArrayList(rows));
        });
    }

    @FXML
    private void followSelected() {
        UserRow row = resultsTable.getSelectionModel().getSelectedItem();
        if (row == null) {
            messageLabel.setText("Select a user first.");
            return;
        }

        String me = session.getUsername();
        Async.run(() -> socialService.follow(me, row.getUsername()), ok -> {
            if (ok) {
                messageLabel.setText("You started following: " + row.getUsername());
            } else {
                messageLabel.setText("Follow failed (already following / invalid user).");
            }
            search();
            refreshLists(null);
        });
    }

    @FXML
    private void unfollowSelected() {
        UserRow row = resultsTable.getSelectionModel().getSelectedItem();
        if (row == null) {
            messageLabel.setText("Select a user first.");
            return;
        }

        String me = session.getUsername();
        Async.run(() -> socialService.unfollow(me, row.getUsername()), ok -> {
            if (ok) {
                messageLabel.setText("You stopped following: " + row.getUsername());
            } else {
                messageLabel.setText("Unfollow failed (not following).");
            }
            search();
            refreshLists(null);
        });
    }

    @FXML
    private void refreshLists(javafx.event.ActionEvent event) {
        String me = session.getUsername();
        Async.run(() -> List.of(socialService.getFollowingOf(me), socialService.getFollowersOf(me)), lists -> {
            followingList.setItems(FXCollections.observableArrayList(lists.get(0)));
            followersList.setItems(FXCollections.observableArrayList(lists.get(1)));
        });
    }
}
