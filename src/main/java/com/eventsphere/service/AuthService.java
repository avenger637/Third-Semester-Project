package com.eventsphere.service;

import com.eventsphere.model.Role;
import com.eventsphere.model.User;
import com.eventsphere.repository.UserRepository;
import com.eventsphere.security.PasswordHasher;

import java.sql.SQLException;

public final class AuthService {
    private final UserRepository users;
    private final PasswordHasher passwords;
    public AuthService(UserRepository users, PasswordHasher passwords) {
        this.users = users; this.passwords = passwords;
    }

    public User login(String email, String password) throws SQLException {
        String hash = users.findPasswordHash(email).orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwords.verify(password, hash)) throw new IllegalArgumentException("Invalid email or password");
        return users.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Account is inactive"));
    }

    public User register(String name, String email, String password) throws SQLException {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        if (email == null || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Enter a valid email address");
        return users.create(name, email, passwords.hash(password), Role.PARTICIPANT);
    }
}
