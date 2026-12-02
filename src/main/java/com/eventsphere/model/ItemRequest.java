package com.eventsphere.model;

import java.time.LocalDateTime;

public record ItemRequest(int id, int eventId, int organizerId, String itemName,
                          int quantity, String status, LocalDateTime createdAt) { }
