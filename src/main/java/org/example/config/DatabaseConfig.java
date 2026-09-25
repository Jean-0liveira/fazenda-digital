package org.example.config;

import org.flywaydb.core.Flyway;

public class DatabaseConfig {

    private static final String DATABASE_URL = "jdbc:sqlite:database/fazenda.db";

    public static void migrate() {
        Flyway.configure()
                .dataSource(DATABASE_URL, null, null)
                .load()
                .migrate();
    }
}