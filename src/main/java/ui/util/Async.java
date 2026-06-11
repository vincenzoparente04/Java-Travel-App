package ui.util;

import javafx.concurrent.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Runs blocking work (DB calls) off the JavaFX Application Thread.
 * Success/error callbacks are invoked back on the FX thread.
 */
public final class Async {

    private static final Logger log = LoggerFactory.getLogger(Async.class);

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "sealy-worker");
        t.setDaemon(true);
        return t;
    });

    private Async() {
    }

    public static <T> void run(Callable<T> work, Consumer<T> onSuccess) {
        run(work, onSuccess, Async::reportError);
    }

    public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(e -> onSuccess.accept(task.getValue()));
        task.setOnFailed(e -> onError.accept(task.getException()));
        EXECUTOR.execute(task);
    }

    private static void reportError(Throwable t) {
        log.error("Background task failed", t);
        Alerts.error(t.getMessage() != null ? t.getMessage() : "Unexpected error");
    }

    public static void shutdown() {
        EXECUTOR.shutdownNow();
    }
}
