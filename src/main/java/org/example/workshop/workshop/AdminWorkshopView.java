package org.example.workshop.workshop;

import java.time.LocalDateTime;

public record AdminWorkshopView(

        Long id,
        String title,
        String category,
        String presenter,
        int durationMinutes,
        int capacity,
        LocalDateTime startTime,
        long bookingCount,
        long seatsLeft,
        boolean started

) {
}
