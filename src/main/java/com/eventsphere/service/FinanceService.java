package com.eventsphere.service;

import com.eventsphere.model.Role;
import com.eventsphere.model.User;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.FinanceRepository;

import java.math.BigDecimal;
import java.sql.SQLException;

public final class FinanceService {
    private final EventRepository events;
    private final FinanceRepository finance;
    public FinanceService(EventRepository events, FinanceRepository finance) {
        this.events = events; this.finance = finance;
    }

    public void recordExpense(User actor, int eventId, String description, BigDecimal amount) throws SQLException {
        if (actor == null || actor.role() != Role.ORGANIZER && actor.role() != Role.ADMIN)
            throw new SecurityException("Organizer account required");
        if (description == null || description.isBlank() || amount == null || amount.signum() <= 0)
            throw new IllegalArgumentException("Description and positive amount are required");
        if (actor.role() == Role.ORGANIZER && !events.isOrganizerAssigned(eventId, actor.id()))
            throw new SecurityException("You are not assigned to this event");
        finance.recordExpense(eventId, actor.id(), description, amount);
    }
}
