package org.example.workshop.workshop;

public record WorkshopRequest(String title, String category, String presenter, Integer durationMinutes, Integer capacity) {
}
