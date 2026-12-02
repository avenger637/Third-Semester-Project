package com.eventsphere.service;

import com.eventsphere.model.Role;
import com.eventsphere.model.User;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.RegistrationRepository;

import java.sql.SQLException;
import java.util.List;

public final class RegistrationService {
    private final EventRepository events;
    private final RegistrationRepository registrations;
    public RegistrationService(EventRepository events, RegistrationRepository registrations) {
        this.events = events; this.registrations = registrations;
    }

    public void register(User actor, int eventId) throws SQLException {
        requireParticipant(actor);
        var event = events.findById(eventId).orElseThrow(() -> new IllegalArgumentException("Event not found"));
        if (!"PUBLISHED".equals(event.status())) throw new IllegalArgumentException("This event is not open for registration");
        registrations.register(eventId, actor.id());
    }

    public boolean cancel(User actor, int eventId) throws SQLException {
        requireParticipant(actor);
        return registrations.cancel(eventId, actor.id());
    }

    public List<com.eventsphere.model.Registration> mine(User actor) throws SQLException {
        requireParticipant(actor);
        return registrations.forParticipant(actor.id());
    }

    private void requireParticipant(User actor) {
        if (actor == null || actor.role() != Role.PARTICIPANT)
            throw new SecurityException("Participant account required");
    }
}
