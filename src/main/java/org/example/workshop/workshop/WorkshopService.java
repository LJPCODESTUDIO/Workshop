package org.example.workshop.workshop;

import org.example.workshop.booking.Booking;
import org.example.workshop.error.DuplicateWorkshopException;
import org.example.workshop.error.WorkshopNotFoundException;
import org.example.workshop.booking.BookingRepository;
import org.example.workshop.booking.RegistrationView;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class WorkshopService {
    private final WorkshopRepository repository;
    private final BookingRepository bookingRepository;

    public WorkshopService(WorkshopRepository repository, BookingRepository bookingRepository) {
        this.repository = repository;
        this.bookingRepository = bookingRepository;
    }

    // Getters
    public List<WorkshopResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(WorkshopResponse::from)
                .toList();
    }

    public WorkshopResponse findById(long id) {
        return repository.findById(id)
                .map(WorkshopResponse::from)
                .orElseThrow(() -> new WorkshopNotFoundException(id));
    }

    public List<WorkshopView> findByCategory(Long studentId, String category) {
        return repository.findByCategoryContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(category, LocalDateTime.now())
                .stream()
                .map(w -> createWorkshopView(w, studentId))
                .toList();
    }

    public List<WorkshopView> searchByTitle(Long studentId, String title) {
        return repository.findByTitleContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(title, LocalDateTime.now())
                .stream()
                .map(w -> createWorkshopView(w, studentId))
                .toList();
    }

    public List<WorkshopView> findByPresenter(Long studentId, String presenter) {
        return repository.findByPresenterContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(presenter, LocalDateTime.now())
                .stream()
                .map(w -> createWorkshopView(w, studentId))
                .toList();
    }

    public List<WorkshopView> findByCategoryAndPresenter(Long studentId, String category, String presenter) {
        return repository.findByCategoryContainingIgnoreCaseAndPresenterContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(category, presenter, LocalDateTime.now())
                .stream()
                .map(w -> createWorkshopView(w, studentId))
                .toList();
    }

    public List<WorkshopView> findByCategoryAndTitle(Long studentId, String category, String title) {
        return repository.findByCategoryContainingIgnoreCaseAndTitleContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(category, title, LocalDateTime.now())
                .stream()
                .map(w -> createWorkshopView(w, studentId))
                .toList();
    }

    public List<WorkshopView> findByPresenterAndTitle(Long studentId, String presenter, String title) {
        return repository.findByPresenterContainingIgnoreCaseAndTitleContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(presenter, title, LocalDateTime.now())
                .stream()
                .map(w -> createWorkshopView(w, studentId))
                .toList();
    }

    public List<WorkshopView> findByAll(Long studentId, String category, String presenter, String title) {
        return repository.findByCategoryContainingIgnoreCaseAndPresenterContainingIgnoreCaseAndTitleContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(category, presenter, title, LocalDateTime.now())
                .stream()
                .map(w -> createWorkshopView(w, studentId))
                .toList();
    }

    // Setters
    @Transactional
    public WorkshopResponse add(WorkshopRequest request) {
        validateRequest(request);
        if (request.startTime() == null ||
                !request.startTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The workshop must start in the future");
        }
        if (repository.existsByTitleIgnoreCaseAndCategoryIgnoreCaseAndPresenterIgnoreCase(
                request.title(), request.category(), request.presenter())) {
            throw new DuplicateWorkshopException(
                    request.title(), request.category(), request.presenter());
        }
        Workshop workshop = new Workshop(
                request.title(),
                request.category(),
                request.presenter(),
                request.durationMinutes(),
                request.capacity());
        workshop.setStartTime(request.startTime());
        return WorkshopResponse.from(repository.save(workshop));
    }

    // Update a workshop
    @Transactional
    public Optional<WorkshopResponse> update(long id, WorkshopRequest request) {
        Optional<Workshop> result = repository.findByIdForUpdate(id);
        if (result.isEmpty()) {
            return Optional.empty();
        }
        validateRequest(request);
        Workshop workshop = result.get();
        long bookingCount = bookingRepository.countByWorkshopId(id);
        if (request.capacity() < bookingCount) {
            throw new IllegalStateException(
                    "Capacity cannot be less than the current booking count");
        }
        workshop.setTitle(request.title());
        workshop.setCategory(request.category());
        workshop.setPresenter(request.presenter());
        workshop.setDurationMinutes(request.durationMinutes());
        workshop.setCapacity(request.capacity());
        if (request.startTime() != null) {
            workshop.setStartTime(request.startTime());
        }
        Workshop updatedWorkshop = repository.save(workshop);
        return Optional.of(WorkshopResponse.from(updatedWorkshop));
    }

    // Delete a workshop
    @Transactional
    public boolean delete(long id) {
        Optional<Workshop> result = repository.findByIdForUpdate(id);
        if (result.isEmpty()) {
            return false;
        }
        if (bookingRepository.countByWorkshopId(id) > 0) {
            throw new IllegalStateException(
                    "Cannot delete a workshop that has bookings");
        }
        repository.delete(result.get());
        return true;
    }
    
    public List<WorkshopView> findUpcoming(Long studentId) {
        return repository.findByStartTimeAfterOrderByStartTimeAsc(LocalDateTime.now())
                .stream()
                .map(workshop -> createWorkshopView(workshop, studentId))
                .toList();
    }

    public WorkshopView findDetails(long id, Long studentId) {
        Workshop workshop = repository.findById(id)
                .orElseThrow(() -> new WorkshopNotFoundException(id));
        return createWorkshopView(workshop, studentId);
    }

    private WorkshopView createWorkshopView(Workshop workshop, Long studentId) {
        long bookedSeats = bookingRepository.countByWorkshopId(workshop.getId());
        long seatsLeft = Math.max(0, workshop.getCapacity() - bookedSeats);
        boolean started = !workshop.getStartTime().isAfter(LocalDateTime.now());
        boolean alreadyBooked = studentId != null &&
                bookingRepository.existsByStudentIdAndWorkshopId(
                        studentId, workshop.getId());
        return new WorkshopView(
                workshop.getId(),
                workshop.getTitle(),
                workshop.getCategory(),
                workshop.getPresenter(),
                workshop.getDurationMinutes(),
                workshop.getCapacity(),
                workshop.getStartTime(),
                seatsLeft,
                started,
                alreadyBooked);
    }

    public List<AdminWorkshopView> findAllForAdmin() {
        return repository.findAll(Sort.by("startTime"))
                .stream()
                .map(this::createAdminWorkshopView)
                .toList();
    }

    public AdminWorkshopView findAdminDetails(long id) {
        Workshop workshop = repository.findById(id)
                .orElseThrow(() -> new WorkshopNotFoundException(id));
        return createAdminWorkshopView(workshop);
    }

    public WorkshopForm findWorkshopForm(long id) {
        Workshop workshop = repository.findById(id)
                .orElseThrow(() -> new WorkshopNotFoundException(id));
        return new WorkshopForm(
                workshop.getTitle(),
                workshop.getCategory(),
                workshop.getPresenter(),
                workshop.getDurationMinutes(),
                workshop.getCapacity(),
                workshop.getStartTime());
    }

    @Transactional
    public void createWorkshop(WorkshopForm form) {
        if (form.startTime() == null ||
                !form.startTime().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "The workshop must start in the future");
        }
        Workshop workshop = new Workshop(
                form.title(),
                form.category(),
                form.presenter(),
                form.durationMinutes(),
                form.capacity());
        workshop.setStartTime(form.startTime());
        repository.save(workshop);
    }

    @Transactional
    public void updateWorkshop(long id, WorkshopForm form) {
        Workshop workshop = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new WorkshopNotFoundException(id));
        long bookingCount = bookingRepository.countByWorkshopId(id);
        if (form.capacity() == null || form.capacity() < bookingCount) {
            throw new IllegalStateException(
                    "Capacity cannot be less than the current booking count of "
                            + bookingCount);
        }
        workshop.setTitle(form.title());
        workshop.setCategory(form.category());
        workshop.setPresenter(form.presenter());
        workshop.setDurationMinutes(form.durationMinutes());
        workshop.setCapacity(form.capacity());
        workshop.setStartTime(form.startTime());
        repository.save(workshop);
    }

    @Transactional
    public void deleteWorkshop(long id) {
        Workshop workshop = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new WorkshopNotFoundException(id));
        long bookingCount = bookingRepository.countByWorkshopId(id);
        if (bookingCount > 0) {
            throw new IllegalStateException(
                    "Cannot delete a workshop that has bookings");
        }
        repository.delete(workshop);
    }

    public List<RegistrationView> findRegistrations(long id) {
        if (!repository.existsById(id)) {
            throw new WorkshopNotFoundException(id);
        }
        return bookingRepository.findWorkshopRegistrations(id)
                .stream()
                .map(booking -> new RegistrationView(
                        booking.getId(),
                        booking.getStudent().getId(),
                        booking.getStudent().getFullName(),
                        booking.getStudent().getEmail(),
                        booking.getBookedAt()))
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void deletePastBooking(long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalStateException("Booking not found"));
        Workshop workshop = repository.findByIdForUpdate(booking.getWorkshop().getId())
                .orElseThrow(() -> new WorkshopNotFoundException(booking.getWorkshop().getId()));
        if (workshop.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "You cannot delete a booking that hasn't happened yet");
        }
        bookingRepository.delete(booking);
    }

    private AdminWorkshopView createAdminWorkshopView(Workshop workshop) {
        long bookingCount = bookingRepository.countByWorkshopId(workshop.getId());
        long seatsLeft = Math.max(0, workshop.getCapacity() - bookingCount);
        boolean started = !workshop.getStartTime().isAfter(LocalDateTime.now());
        return new AdminWorkshopView(
                workshop.getId(),
                workshop.getTitle(),
                workshop.getCategory(),
                workshop.getPresenter(),
                workshop.getDurationMinutes(),
                workshop.getCapacity(),
                workshop.getStartTime(),
                bookingCount,
                seatsLeft,
                started);
    }

    // Validate REST API requests
    private void validateRequest(WorkshopRequest request) {
        if (request.title() == null || request.title().isBlank() ||
                request.title().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid title");
        }
        if (request.category() == null || request.category().isBlank() ||
                request.category().length() > 40) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category");
        }
        if (request.presenter() == null || request.presenter().isBlank() ||
                request.presenter().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid presenter");
        }
        if (request.durationMinutes() == null ||
                request.durationMinutes() < 15 || request.durationMinutes() > 480) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid duration");
        }
        if (request.capacity() == null ||
                request.capacity() < 1 || request.capacity() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid capacity");
        }
    }
}