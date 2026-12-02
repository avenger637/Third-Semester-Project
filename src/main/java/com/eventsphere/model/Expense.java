package com.eventsphere.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Expense(int id, int eventId, int organizerId, String description,
                      BigDecimal amount, LocalDateTime createdAt) { }
