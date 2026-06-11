package sealytravel.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

/**
 * Holds the single pooled DataSource for the whole application.
 */
public final class Database {

    private static HikariDataSource dataSource;

    private Database() {
    }

    public static synchronized DataSource get() {
        if (dataSource == null) {
            HikariConfig config = new HikariConfig();
            AppConfig appConfig = AppConfig.load();
            config.setJdbcUrl(appConfig.getDbUrl());
            config.setUsername(appConfig.getDbUser());
            config.setPassword(appConfig.getDbPassword());
            config.setMaximumPoolSize(5);
            config.setPoolName("sealy-pool");
            dataSource = new HikariDataSource(config);
        }
        return dataSource;
    }

    public static synchronized void close() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }
}
