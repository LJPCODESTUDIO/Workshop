package org.example.workshop.workshop;

import java.time.LocalDateTime;

public record WorkshopView(
        Long id,
        String title,
        String category,
        String presenter,
        int durationMinutes,
        int capacity,
        LocalDateTime startTime,
        long seatsLeft,
        boolean started,
        boolean alreadyBooked
) {
}