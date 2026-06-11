package sealytravel.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Application configuration. Database credentials are resolved in order:
 * 1. Environment variables (DB_URL, DB_USER, DB_PASSWORD)
 * 2. config.properties in the working directory
 * 3. ~/.sealytravel/config.properties
 *
 * Credentials must never be committed to source control; see config.example.properties.
 */
public final class AppConfig {

    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    private AppConfig(String dbUrl, String dbUser, String dbPassword) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    public static AppConfig load() {
        Properties fileProps = loadFileProperties();

        String url = resolve("DB_URL", "db.url", fileProps);
        String user = resolve("DB_USER", "db.user", fileProps);
        String password = resolve("DB_PASSWORD", "db.password", fileProps);

        if (url == null || user == null || password == null) {
            throw new IllegalStateException(
                    "Missing database configuration. Set the DB_URL, DB_USER and DB_PASSWORD "
                            + "environment variables, or create a config.properties file "
                            + "(see config.example.properties).");
        }
        return new AppConfig(url, user, password);
    }

    private static String resolve(String envKey, String propKey, Properties fileProps) {
        String value = System.getenv(envKey);
        if (value == null || value.isBlank()) {
            value = fileProps.getProperty(propKey);
        }
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private static Properties loadFileProperties() {
        Properties props = new Properties();
        Path[] candidates = {
                Path.of("config.properties"),
                Path.of(System.getProperty("user.home"), ".sealytravel", "config.properties")
        };
        for (Path candidate : candidates) {
            if (Files.isReadable(candidate)) {
                try (InputStream in = Files.newInputStream(candidate)) {
                    props.load(in);
                    return props;
                } catch (IOException e) {
                    throw new IllegalStateException("Cannot read " + candidate, e);
                }
            }
        }
        return props;
    }

    public String getDbUrl() { return dbUrl; }
    public String getDbUser() { return dbUser; }
    public String getDbPassword() { return dbPassword; }
}
