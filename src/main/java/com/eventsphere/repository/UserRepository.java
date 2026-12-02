package com.eventsphere.repository;

import com.eventsphere.db.Database;
import com.eventsphere.model.Role;
import com.eventsphere.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class UserRepository {
    private final Database database;
    public UserRepository(Database database) { this.database = database; }

    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = "SELECT user_id,full_name,email,role FROM users WHERE lower(email)=lower(?) AND active";
        try (Connection c = database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, email.trim());
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? Optional.of(readUser(rs)) : Optional.empty();
            }
        }
    }

    public Optional<String> findPasswordHash(String email) throws SQLException {
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("SELECT password_hash FROM users WHERE lower(email)=lower(?) AND active")) {
            p.setString(1, email.trim());
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? Optional.of(rs.getString(1)) : Optional.empty();
            }
        }
    }

    public User create(String name, String email, String hash, Role role) throws SQLException {
        String sql = "INSERT INTO users(full_name,email,password_hash,role) VALUES(?,?,?,?) RETURNING user_id,full_name,email,role";
        try (Connection c = database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, name.trim());
            p.setString(2, email.trim().toLowerCase());
            p.setString(3, hash);
            p.setString(4, role.name());
            try (ResultSet rs = p.executeQuery()) { rs.next(); return readUser(rs); }
        }
    }

    public List<User> findByRole(Role role) throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("SELECT user_id,full_name,email,role FROM users WHERE role=? AND active ORDER BY user_id")) {
            p.setString(1, role.name());
            try (ResultSet rs = p.executeQuery()) { while (rs.next()) users.add(readUser(rs)); }
        }
        return users;
    }

    public long countAdmins() throws SQLException {
        try (Connection c = database.connect(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT count(*) FROM users WHERE role='ADMIN'")) {
            rs.next(); return rs.getLong(1);
        }
    }

    private User readUser(ResultSet rs) throws SQLException {
        return new User(rs.getInt("user_id"), rs.getString("full_name"),
                rs.getString("email"), Role.valueOf(rs.getString("role")));
    }
}
