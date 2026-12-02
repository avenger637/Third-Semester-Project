package com.eventsphere.model;

import java.time.LocalDateTime;

public record Registration(int id, int eventId, int participantId, String status,
                           LocalDateTime registeredAt) { }
