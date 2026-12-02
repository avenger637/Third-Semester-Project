package com.eventsphere.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Event(int id, String title, String description, LocalDateTime startsAt,
                    LocalDateTime endsAt, int createdBy, String status, BigDecimal budget) {
    @Override
    public String toString() {
        return "#" + id + " " + title + " — " + startsAt.toString().replace('T', ' ')
                + " [" + status + "]";
    }
}
