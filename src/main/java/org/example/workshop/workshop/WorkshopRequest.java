package org.example.workshop.workshop;

import java.time.LocalDateTime;

public record WorkshopRequest(String title, String category, String presenter, Integer durationMinutes, Integer capacity, LocalDateTime startTime) {
}