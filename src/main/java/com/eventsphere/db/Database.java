package com.eventsphere.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private final String url;
    private final String username;
    private final String password;

    public Database() {
        url = "jdbc:postgresql://aws-0-ap-southeast-2.pooler.supabase.com:5432/postgres?sslmode=require";
        user = "postgres.xfmoiywqsbzaqjlnbuhs";
        password ="dunesday@2026";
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
