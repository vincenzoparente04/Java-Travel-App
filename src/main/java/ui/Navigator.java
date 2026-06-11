package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import ui.util.ThemeManager;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

/**
 * Central navigation: loads FXML views with the application's controller factory,
 * swaps the home content area, opens modal dialogs and switches top-level scenes.
 */
public class Navigator {

    public enum View {
        LOGIN("/pages/login/LoginPage.fxml"),
        REGISTER("/pages/login/RegisterPage.fxml"),
        HOME("/pages/HomePage.fxml"),
        PROFILE("/pages/ProfilePage.fxml"),
        STORE("/pages/StorePage.fxml"),
        CART("/pages/CartPage.fxml"),
        BOOKINGS("/pages/BookingPage.fxml"),
        DIARY("/pages/diary/DiaryPage.fxml"),
        DIARY_CREATE("/pages/diary/CreateDiaryPage.fxml"),
        DIARY_CARD("/pages/diary/DiaryCard.fxml"),
        DIARY_READ("/pages/diary/DiaryReadPage.fxml"),
        DIARY_MODIFY("/pages/diary/DiaryModifyPage.fxml"),
        SCHEDULE("/pages/schedule/SchedulePage.fxml"),
        SCHEDULE_CREATE("/pages/schedule/CreateSchedulePage.fxml"),
        SCHEDULE_MODIFY("/pages/schedule/ModifySchedulePage.fxml"),
        CONVERSATIONS("/pages/ConversationListPage.fxml"),
        CHATROOM("/pages/ChatroomPage.fxml"),
        SOCIAL("/pages/social/SocialPage.fxml"),
        SETTINGS("/pages/SettingsPage.fxml"),
        EXPENSES("/pages/expenses/ExpensesPage.fxml"),
        EXPENSE_DIALOG("/pages/expenses/ExpenseDialog.fxml");

        private final String fxmlPath;

        View(String fxmlPath) {
            this.fxmlPath = fxmlPath;
        }
    }

    public record ViewHandle<C>(Parent root, C controller) {
    }

    private final Callback<Class<?>, Object> controllerFactory;
    private Stage primaryStage;
    private StackPane contentHost;

    public Navigator(Callback<Class<?>, Object> controllerFactory) {
        this.controllerFactory = controllerFactory;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    /** Called by the home page so child views can be swapped into its content area. */
    public void setContentHost(StackPane host) {
        this.contentHost = host;
    }

    public <C> ViewHandle<C> load(View view) {
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(view.fxmlPath));
        loader.setControllerFactory(controllerFactory);
        try {
            Parent root = loader.load();
            return new ViewHandle<>(root, loader.getController());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load view " + view, e);
        }
    }

    public <C> C showInContent(View view) {
        ViewHandle<C> handle = load(view);
        contentHost.getChildren().setAll(handle.root());
        return handle.controller();
    }

    /**
     * Loads a view, lets the caller configure its controller, then shows it
     * as a modal window and blocks until it is closed.
     */
    public <C> C openModal(View view, String title, Consumer<C> beforeShow) {
        ViewHandle<C> handle = load(view);
        beforeShow.accept(handle.controller());

        Stage stage = new Stage();
        stage.setTitle(title);
        stage.initModality(Modality.APPLICATION_MODAL);
        if (primaryStage != null) {
            stage.initOwner(primaryStage);
        }
        Scene scene = new Scene(handle.root());
        ThemeManager.apply(scene);
        stage.setScene(scene);
        stage.showAndWait();
        return handle.controller();
    }

    public void switchToLogin() {
        ViewHandle<?> handle = load(View.LOGIN);
        Scene scene = new Scene(handle.root(), 480, 560);
        ThemeManager.apply(scene);
        primaryStage.setMaximized(false);
        primaryStage.setScene(scene);
        primaryStage.setTitle("SealY Travel — Login");
        primaryStage.centerOnScreen();
    }

    public void switchToHome() {
        ViewHandle<?> handle = load(View.HOME);
        Scene scene = new Scene(handle.root());
        ThemeManager.apply(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle("SealY Travel");
        primaryStage.setMaximized(true);
        primaryStage.centerOnScreen();
    }
}
