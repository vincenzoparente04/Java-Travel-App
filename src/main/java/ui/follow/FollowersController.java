package ui.follow;

import facade.SocialFacade;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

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

    private final SocialFacade facade = SocialFacade.getInstance();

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

        List<String> usernames = facade.searchUsers(q);
        if (usernames.isEmpty()) {
            messageLabel.setText("No users found.");
            resultsTable.setItems(FXCollections.observableArrayList());
            return;
        }

        List<UserRow> rows = new ArrayList<>();
        for (String u : usernames) {
            boolean following = facade.isFollowing(u);
            rows.add(new UserRow(u, following ? "Following" : "Not following"));
        }

        resultsTable.setItems(FXCollections.observableArrayList(rows));
        messageLabel.setText("Found " + rows.size() + " user(s).");
    }

    @FXML
    private void followSelected() {
        UserRow row = resultsTable.getSelectionModel().getSelectedItem();
        if (row == null) {
            messageLabel.setText("Select a user first.");
            return;
        }

        boolean ok = facade.followUser(row.getUsername());
        if (ok) {
            messageLabel.setText("You started following: " + row.getUsername());
        } else {
            messageLabel.setText("Follow failed (already following / invalid user / not logged in).");
        }

        search();       // refresh statuses
        refreshLists(null);
    }

    @FXML
    private void unfollowSelected() {
        UserRow row = resultsTable.getSelectionModel().getSelectedItem();
        if (row == null) {
            messageLabel.setText("Select a user first.");
            return;
        }

        boolean ok = facade.unfollowUser(row.getUsername());
        if (ok) {
            messageLabel.setText("You stopped following: " + row.getUsername());
        } else {
            messageLabel.setText("Unfollow failed (not following / not logged in).");
        }

        search();       // refresh statuses
        refreshLists(null);
    }

    @FXML
    private void refreshLists(javafx.event.ActionEvent event) {
        List<String> following = facade.getMyFollowing();
        List<String> followers = facade.getMyFollowers();

        followingList.setItems(FXCollections.observableArrayList(following));
        followersList.setItems(FXCollections.observableArrayList(followers));
    }
}
