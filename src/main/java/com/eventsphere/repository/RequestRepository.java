package com.eventsphere.repository;

import com.eventsphere.db.Database;
import com.eventsphere.dsa.Queue;
import com.eventsphere.model.ItemRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class RequestRepository {
    private final Database database;
    public RequestRepository(Database database) { this.database = database; }

    public void create(int eventId, int organizerId, String item, int quantity) throws SQLException {
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("INSERT INTO item_requests(event_id,organizer_id,item_name,quantity) VALUES(?,?,?,?)")) {
            p.setInt(1, eventId); p.setInt(2, organizerId); p.setString(3, item.trim());
            p.setInt(4, quantity); p.executeUpdate();
        }
    }

    public List<ItemRequest> allPending() throws SQLException {
        List<ItemRequest> rows = new ArrayList<>();
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("SELECT * FROM item_requests WHERE status='PENDING' ORDER BY created_at")) {
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) rows.add(read(rs));
            }
        }
        return rows;
    }

    public List<ItemRequest> forOrganizer(int organizerId) throws SQLException {
        List<ItemRequest> rows = new ArrayList<>();
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("SELECT * FROM item_requests WHERE organizer_id=? ORDER BY created_at DESC")) {
            p.setInt(1, organizerId);
            try (ResultSet rs = p.executeQuery()) { while (rs.next()) rows.add(read(rs)); }
        }
        return rows;
    }

    public boolean setStatus(int id, String status) throws SQLException {
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("UPDATE item_requests SET status=? WHERE request_id=? AND status='PENDING'")) {
            p.setString(1, status); p.setInt(2, id); return p.executeUpdate() == 1;
        }
    }

    public Queue<ItemRequest> pendingQueue() throws SQLException {
        Queue<ItemRequest> queue = new Queue<>();
        for (ItemRequest request : allPending()) queue.enqueue(request);
        return queue;
    }

    private ItemRequest read(ResultSet rs) throws SQLException {
        return new ItemRequest(rs.getInt("request_id"), rs.getInt("event_id"),
                rs.getInt("organizer_id"), rs.getString("item_name"), rs.getInt("quantity"),
                rs.getString("status"), rs.getTimestamp("created_at").toLocalDateTime());
    }
}
