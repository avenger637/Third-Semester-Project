package com.eventsphere.service;

import com.eventsphere.dsa.HashTable;
import com.eventsphere.dsa.LinkedList;
import com.eventsphere.dsa.Sorts;
import com.eventsphere.model.Event;
import com.eventsphere.model.Role;
import com.eventsphere.model.User;
import com.eventsphere.repository.EventRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public final class EventService {
    private final EventRepository events;
    private final HashTable<Integer, Event> eventIndex = new HashTable<>();
    public EventService(EventRepository events) { this.events = events; }

    public Event create(User actor, String title, String description, LocalDateTime starts,
                        LocalDateTime ends, BigDecimal budget) throws SQLException {
        requireRole(actor, Role.ADMIN);
        if (title == null || title.isBlank() || starts == null || ends == null || !ends.isAfter(starts))
            throw new IllegalArgumentException("Enter a title and a valid start/end time");
        if (budget == null || budget.signum() < 0) throw new IllegalArgumentException("Budget cannot be negative");
        Event event = events.create(title, description == null ? "" : description,
                Timestamp.valueOf(starts), Timestamp.valueOf(ends), actor.id(), "PLANNED", budget);
        eventIndex.put(event.id(), event);
        return event;
    }

    public List<Event> list(User actor) throws SQLException {
        List<Event> visible = events.visibleTo(actor);
        eventIndex.clear();
        for (Event event : visible) eventIndex.put(event.id(), event);
        return visible;
    }

    public Event find(User actor, int id) throws SQLException {
        // Refresh through the caller's visibility scope before consulting the shared cache.
        for (Event event : list(actor)) if (event.id() == id) return event;
        throw new IllegalArgumentException("Event is not available");
    }

    public void assignOrganizer(User actor, int eventId, int organizerId) throws SQLException {
        requireRole(actor, Role.ADMIN);
        events.assignOrganizer(eventId, organizerId);
    }

    public void publish(User actor, int eventId) throws SQLException {
        requireRole(actor, Role.ADMIN);
        events.updateStatus(eventId, "PUBLISHED");
        eventIndex.remove(eventId);
    }

    public LinkedList<Event> searchAndSort(User actor, String query) throws SQLException {
        LinkedList<Event> matches = new LinkedList<>();
        String normalized = query == null ? "" : query.toLowerCase();
        for (Event event : list(actor)) {
            if (event.title().toLowerCase().contains(normalized)) matches.add(event);
        }
        return Sorts.mergeSort(matches, Comparator.comparing(Event::startsAt));
    }

    public boolean organizerOwns(User actor, int eventId) throws SQLException {
        return actor.role() == Role.ORGANIZER && events.isOrganizerAssigned(eventId, actor.id());
    }

    private void requireRole(User user, Role role) {
        if (user == null || user.role() != role) throw new SecurityException("This operation requires " + role);
    }
}
