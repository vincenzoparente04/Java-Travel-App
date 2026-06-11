package sealytravel;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sealytravel.config.Database;
import ui.util.Alerts;
import ui.util.Async;

public class App extends Application {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    @Override
    public void start(Stage stage) {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            log.error("Unhandled exception on thread {}", thread.getName(), throwable);
            if (Platform.isFxApplicationThread()) {
                Alerts.error(throwable.getMessage() != null ? throwable.getMessage() : "Unexpected error");
            }
        });

        AppContext context = new AppContext(Database.get());
        context.navigator().setPrimaryStage(stage);
        context.navigator().switchToLogin();
        stage.show();
    }

    @Override
    public void stop() {
        Async.shutdown();
        Database.close();
    }
}
