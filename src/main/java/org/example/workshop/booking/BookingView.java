package org.example.workshop.booking;

import java.time.LocalDateTime;

public record BookingView(
        Long id,
        Long workshopId,
        String title,
        String category,
        String presenter,
        int durationMinutes,
        LocalDateTime startTime,
        LocalDateTime bookedAt,
        boolean canCancel
) {
}