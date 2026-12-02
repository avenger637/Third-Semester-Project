package com.eventsphere.repository;

import com.eventsphere.db.Database;
import com.eventsphere.model.Event;
import com.eventsphere.model.Role;
import com.eventsphere.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class EventRepository {
    private final Database database;
    public EventRepository(Database database) { this.database = database; }

    public Event create(String title, String description, Timestamp starts, Timestamp ends,
                        int creatorId, String status, java.math.BigDecimal budget) throws SQLException {
        String sql = "INSERT INTO events(name,description,start_time,end_time,created_by,status,budget) VALUES(?,?,?,?,?,?,?) RETURNING *";
        try (Connection c = database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, title.trim()); p.setString(2, description.trim());
            p.setTimestamp(3, starts); p.setTimestamp(4, ends); p.setInt(5, creatorId);
            p.setString(6, status); p.setBigDecimal(7, budget);
            try (ResultSet rs = p.executeQuery()) { rs.next(); return read(rs); }
        }
    }

    public List<Event> visibleTo(User user) throws SQLException {
        String sql;
        if (user.role() == Role.ADMIN) sql = "SELECT * FROM events ORDER BY start_time";
        else if (user.role() == Role.ORGANIZER)
            sql = "SELECT DISTINCT e.* FROM events e LEFT JOIN event_organizers o ON o.event_id=e.event_id WHERE e.created_by=? OR o.user_id=? ORDER BY e.start_time";
        else sql = "SELECT * FROM events WHERE status='PUBLISHED' ORDER BY start_time";
        List<Event> events = new ArrayList<>();
        try (Connection c = database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            if (user.role() == Role.ORGANIZER) { p.setInt(1, user.id()); p.setInt(2, user.id()); }
            try (ResultSet rs = p.executeQuery()) { while (rs.next()) events.add(read(rs)); }
        }
        return events;
    }

    public Optional<Event> findById(int eventId) throws SQLException {
        try (Connection c = database.connect(); PreparedStatement p = c.prepareStatement("SELECT * FROM events WHERE event_id=?")) {
            p.setInt(1, eventId);
            try (ResultSet rs = p.executeQuery()) { return rs.next() ? Optional.of(read(rs)) : Optional.empty(); }
        }
    }

    public void assignOrganizer(int eventId, int userId) throws SQLException {
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("INSERT INTO event_organizers(event_id,user_id) VALUES(?,?) ON CONFLICT DO NOTHING")) {
            p.setInt(1, eventId); p.setInt(2, userId); p.executeUpdate();
        }
    }

    public boolean isOrganizerAssigned(int eventId, int userId) throws SQLException {
        String sql = "SELECT 1 FROM events e LEFT JOIN event_organizers o ON o.event_id=e.event_id WHERE e.event_id=? AND (e.created_by=? OR o.user_id=?)";
        try (Connection c = database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, eventId); p.setInt(2, userId); p.setInt(3, userId);
            try (ResultSet rs = p.executeQuery()) { return rs.next(); }
        }
    }

    public boolean updateStatus(int eventId, String status) throws SQLException {
        try (Connection c = database.connect(); PreparedStatement p = c.prepareStatement("UPDATE events SET status=? WHERE event_id=?")) {
            p.setString(1, status); p.setInt(2, eventId); return p.executeUpdate() == 1;
        }
    }

    private Event read(ResultSet rs) throws SQLException {
        return new Event(rs.getInt("event_id"), rs.getString("name"), rs.getString("description"),
                rs.getTimestamp("start_time").toLocalDateTime(), rs.getTimestamp("end_time").toLocalDateTime(),
                rs.getInt("created_by"), rs.getString("status"), rs.getBigDecimal("budget"));
    }
}
