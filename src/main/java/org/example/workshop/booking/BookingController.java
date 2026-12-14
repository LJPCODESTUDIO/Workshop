package org.example.workshop.booking;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    // GET requests

    // Display the student's bookings
    @GetMapping
    public String showBookings(Model model, Principal principal) {

        model.addAttribute("bookings",
                service.findMyBookings(principal.getName()));

        return "bookings/list";
    }

    // POST requests

    // Cancel a booking
    @PostMapping("/{id}/cancel")
    public String cancelBooking(
            @PathVariable long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            service.cancelBooking(id, principal.getName());

            redirectAttributes.addFlashAttribute(
                    "success", "Booking cancelled successfully");

        } catch (IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/bookings";
    }
}