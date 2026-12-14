package org.example.workshop.booking;

import java.time.LocalDateTime;

public record RegistrationView(

        Long id,
        Long studentId,
        String fullName,
        String email,
        LocalDateTime bookedAt

) {
}