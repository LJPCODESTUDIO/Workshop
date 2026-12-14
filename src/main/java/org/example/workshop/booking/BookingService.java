package org.example.workshop.booking;

import org.example.workshop.appuser.AppUser;
import org.example.workshop.appuser.AppUserRespository;
import org.example.workshop.appuser.Role;
import org.example.workshop.workshop.Workshop;
import org.example.workshop.workshop.WorkshopRepository;
import org.example.workshop.error.WorkshopNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookingService {
    private final BookingRepository bookingRepository;
    private final WorkshopRepository workshopRepository;
    private final AppUserRespository appUsers;

    public BookingService(BookingRepository bookingRepository,
                          WorkshopRepository workshopRepository,
                          AppUserRespository appUsers) {
        this.bookingRepository = bookingRepository;
        this.workshopRepository = workshopRepository;
        this.appUsers = appUsers;
    }

    private AppUser getStudent(String email) {
        AppUser student = appUsers.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new AccessDeniedException("User not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new AccessDeniedException("Only students can book workshops");
        }
        return student;
    }

    public Long getStudentId(String email) {
        return getStudent(email).getId();
    }

    public List<BookingView> findMyBookings(String email) {
        AppUser student = getStudent(email);
        return bookingRepository.findStudentBookings(student.getId())
                .stream()
                .map(this::createBookingView)
                .toList();
    }

    // Book a workshop
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void bookWorkshop(long workshopId, String email) {
        AppUser student = getStudent(email);
        Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new WorkshopNotFoundException(workshopId));
        if (!workshop.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "Registration is closed. This workshop has already started.");
        }
        if (bookingRepository.existsByStudentIdAndWorkshopId(student.getId(), workshopId)) {
            throw new IllegalStateException("You have already booked this workshop.");
        }
        long bookedSeats = bookingRepository.countByWorkshopId(workshopId);
        if (bookedSeats >= workshop.getCapacity()) {
            throw new IllegalStateException("This workshop is full.");
        }
        Booking booking = new Booking(student, workshop, LocalDateTime.now());
        bookingRepository.save(booking);
    }

    // Cancel a booking
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelBooking(long bookingId, String email) {
        AppUser student = getStudent(email);
        Booking booking = bookingRepository.findOwnedBooking(bookingId, student.getId())
                .orElseThrow(() -> new IllegalStateException("Booking not found"));
        Workshop workshop = workshopRepository.findByIdForUpdate(booking.getWorkshop().getId())
                .orElseThrow(() -> new WorkshopNotFoundException(booking.getWorkshop().getId()));
        if (!workshop.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "You cannot cancel a workshop that has already started");
        }
        bookingRepository.delete(booking);
    }

    private BookingView createBookingView(Booking booking) {
        Workshop workshop = booking.getWorkshop();
        boolean canCancel = workshop.getStartTime().isAfter(LocalDateTime.now());
        return new BookingView(
                booking.getId(),
                workshop.getId(),
                workshop.getTitle(),
                workshop.getCategory(),
                workshop.getPresenter(),
                workshop.getDurationMinutes(),
                workshop.getStartTime(),
                booking.getBookedAt(),
                canCancel);
    }
}