package com.eventsphere.repository;

import com.eventsphere.db.Database;
import com.eventsphere.model.Registration;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class RegistrationRepository {
    private final Database database;
    public RegistrationRepository(Database database) { this.database = database; }

    public void register(int eventId, int participantId) throws SQLException {
        String sql = """
            INSERT INTO registrations(event_id,participant_id,status) VALUES(?,?,'REGISTERED')
            ON CONFLICT(event_id,participant_id) DO UPDATE SET status='REGISTERED',registered_at=now()
            WHERE registrations.status='CANCELLED'
            """;
        try (Connection c = database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, eventId); p.setInt(2, participantId);
            if (p.executeUpdate() == 0) throw new IllegalStateException("You are already registered for this event");
        }
    }

    public boolean cancel(int eventId, int participantId) throws SQLException {
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("UPDATE registrations SET status='CANCELLED' WHERE event_id=? AND participant_id=? AND status='REGISTERED'")) {
            p.setInt(1, eventId); p.setInt(2, participantId); return p.executeUpdate() == 1;
        }
    }

    public List<Registration> forParticipant(int participantId) throws SQLException {
        List<Registration> rows = new ArrayList<>();
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("SELECT * FROM registrations WHERE participant_id=? ORDER BY registered_at DESC")) {
            p.setInt(1, participantId);
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) rows.add(new Registration(rs.getInt("registration_id"), rs.getInt("event_id"),
                        rs.getInt("participant_id"), rs.getString("status"),
                        rs.getTimestamp("registered_at").toLocalDateTime()));
            }
        }
        return rows;
    }

    public int activeCount(int eventId) throws SQLException {
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("SELECT count(*) FROM registrations WHERE event_id=? AND status='REGISTERED'")) {
            p.setInt(1, eventId);
            try (ResultSet rs = p.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }
}
