package com.eventsphere.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private final String url;
    private final String username;
    private final String password;

    public Database() {
        url = required("DB_URL", "jdbc:postgresql://localhost:5432/eventsphere");
        username = required("DB_USERNAME", null);
        password = required("DB_PASSWORD", null);
    }

    private static String required(String key, String fallback) {
        String value = System.getenv(key);
        if ((value == null || value.isBlank()) && fallback != null) return fallback;
        if (value == null || value.isBlank())
            throw new IllegalStateException(key + " must be configured in the environment");
        return value;
    }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
