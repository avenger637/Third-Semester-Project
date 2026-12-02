package com.eventsphere.repository;

import com.eventsphere.db.Database;
import com.eventsphere.model.Expense;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class FinanceRepository {
    private final Database database;
    public FinanceRepository(Database database) { this.database = database; }

    /** The budget check and insert share a transaction to prevent concurrent overspending. */
    public void recordExpense(int eventId, int organizerId, String description, BigDecimal amount) throws SQLException {
        try (Connection c = database.connect()) {
            c.setAutoCommit(false);
            try {
                BigDecimal budget;
                try (PreparedStatement p = c.prepareStatement("SELECT budget FROM events WHERE event_id=? FOR UPDATE")) {
                    p.setInt(1, eventId);
                    try (ResultSet rs = p.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Event not found");
                        budget = rs.getBigDecimal(1);
                    }
                }
                BigDecimal spent;
                try (PreparedStatement p = c.prepareStatement("SELECT COALESCE(sum(amount),0) FROM expenses WHERE event_id=?")) {
                    p.setInt(1, eventId);
                    try (ResultSet rs = p.executeQuery()) { rs.next(); spent = rs.getBigDecimal(1); }
                }
                if (spent.add(amount).compareTo(budget) > 0)
                    throw new IllegalArgumentException("Expense exceeds the event's remaining budget");
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO expenses(event_id,organizer_id,description,amount) VALUES(?,?,?,?)")) {
                    p.setInt(1, eventId); p.setInt(2, organizerId);
                    p.setString(3, description.trim()); p.setBigDecimal(4, amount); p.executeUpdate();
                }
                c.commit();
            } catch (Exception ex) {
                c.rollback();
                if (ex instanceof SQLException sql) throw sql;
                if (ex instanceof RuntimeException runtime) throw runtime;
                throw new SQLException(ex);
            } finally { c.setAutoCommit(true); }
        }
    }

    public List<Expense> expensesFor(int eventId) throws SQLException {
        List<Expense> rows = new ArrayList<>();
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("SELECT * FROM expenses WHERE event_id=? ORDER BY created_at DESC")) {
            p.setInt(1, eventId);
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) rows.add(new Expense(rs.getInt("expense_id"), rs.getInt("event_id"),
                        rs.getInt("organizer_id"), rs.getString("description"), rs.getBigDecimal("amount"),
                        rs.getTimestamp("created_at").toLocalDateTime()));
            }
        }
        return rows;
    }

    public BigDecimal spent(int eventId) throws SQLException {
        try (Connection c = database.connect();
             PreparedStatement p = c.prepareStatement("SELECT COALESCE(sum(amount),0) FROM expenses WHERE event_id=?")) {
            p.setInt(1, eventId);
            try (ResultSet rs = p.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }
}
