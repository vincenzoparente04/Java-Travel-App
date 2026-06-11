package ui.util;

import javafx.scene.Scene;
import javafx.stage.Window;

import java.util.prefs.Preferences;

/**
 * Applies the application stylesheet and the runtime light/dark toggle.
 * The dark variant is just a ".dark" style class on the scene root, which
 * overrides the looked-up colors defined in theme.css.
 */
public final class ThemeManager {

    private static final String STYLESHEET = ThemeManager.class.getResource("/css/theme.css").toExternalForm();
    private static final String DARK_CLASS = "dark";
    private static final String PREF_KEY = "darkMode";

    private static final Preferences PREFS = Preferences.userNodeForPackage(ThemeManager.class);

    private ThemeManager() {
    }

    public static void apply(Scene scene) {
        if (!scene.getStylesheets().contains(STYLESHEET)) {
            scene.getStylesheets().add(STYLESHEET);
        }
        syncDarkClass(scene);
    }

    public static boolean isDark() {
        return PREFS.getBoolean(PREF_KEY, false);
    }

    public static void setDark(boolean dark) {
        PREFS.putBoolean(PREF_KEY, dark);
        for (Window window : Window.getWindows()) {
            Scene scene = window.getScene();
            if (scene != null) {
                syncDarkClass(scene);
            }
        }
    }

    private static void syncDarkClass(Scene scene) {
        var classes = scene.getRoot().getStyleClass();
        if (isDark()) {
            if (!classes.contains(DARK_CLASS)) {
                classes.add(DARK_CLASS);
            }
        } else {
            classes.remove(DARK_CLASS);
        }
    }
}
