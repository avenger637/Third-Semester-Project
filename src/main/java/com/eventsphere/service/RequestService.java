package com.eventsphere.service;

import com.eventsphere.dsa.Queue;
import com.eventsphere.model.ItemRequest;
import com.eventsphere.model.Role;
import com.eventsphere.model.User;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.RequestRepository;

import java.sql.SQLException;
import java.util.List;

public final class RequestService {
    private final EventRepository events;
    private final RequestRepository requests;
    public RequestService(EventRepository events, RequestRepository requests) {
        this.events = events; this.requests = requests;
    }

    public void submit(User actor, int eventId, String item, int quantity) throws SQLException {
        if (actor == null || actor.role() != Role.ORGANIZER) throw new SecurityException("Organizer account required");
        if (item == null || item.isBlank() || quantity < 1) throw new IllegalArgumentException("Item and positive quantity are required");
        if (!events.isOrganizerAssigned(eventId, actor.id())) throw new SecurityException("You are not assigned to this event");
        requests.create(eventId, actor.id(), item, quantity);
    }

    public List<ItemRequest> forOrganizer(User actor) throws SQLException {
        if (actor == null || actor.role() != Role.ORGANIZER) throw new SecurityException("Organizer account required");
        return requests.forOrganizer(actor.id());
    }

    public Queue<ItemRequest> pendingAsQueue(User actor) throws SQLException {
        if (actor == null || actor.role() != Role.ADMIN) throw new SecurityException("Admin account required");
        return requests.pendingQueue();
    }

    public boolean updateStatus(User actor, int requestId, String status) throws SQLException {
        if (actor == null || actor.role() != Role.ADMIN) throw new SecurityException("Admin account required");
        if (!List.of("APPROVED", "REJECTED", "FULFILLED").contains(status))
            throw new IllegalArgumentException("Invalid request status");
        return requests.setStatus(requestId, status);
    }
}
