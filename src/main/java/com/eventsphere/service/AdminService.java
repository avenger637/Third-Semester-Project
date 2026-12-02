package com.eventsphere.service;

import com.eventsphere.model.Role;
import com.eventsphere.model.User;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.UserRepository;
import com.eventsphere.security.PasswordHasher;

import java.sql.SQLException;

public final class AdminService {
    private final EventRepository events;
    private final UserRepository users;
    private final PasswordHasher passwords;

    public AdminService(EventRepository events, UserRepository users, PasswordHasher passwords) {
        this.events = events;
        this.users = users;
        this.passwords = passwords;
    }

    public User createOrganizer(User actor, String name, String email, String password) throws SQLException {
        requireAdmin(actor);
        if (name == null || name.isBlank() || email == null || email.isBlank())
            throw new IllegalArgumentException("Name and email are required");
        return users.create(name, email, passwords.hash(password), Role.ORGANIZER);
    }

    public void assignOrganizer(User actor, int eventId, int organizerId) throws SQLException {
        requireAdmin(actor);
        User organizer = users.findByRole(Role.ORGANIZER).stream()
                .filter(user -> user.id() == organizerId).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Organizer account not found"));
        events.assignOrganizer(eventId, organizer.id());
    }

    private void requireAdmin(User actor) {
        if (actor == null || actor.role() != Role.ADMIN) throw new SecurityException("Admin account required");
    }
}
