package org.example.workshop.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    long countByWorkshopId(long workshopId);

    boolean existsByStudentIdAndWorkshopId(long studentId, long workshopId);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.workshop
            WHERE b.student.id = :studentId
            ORDER BY b.workshop.startTime ASC
            """)
    List<Booking> findStudentBookings(
            @Param("studentId") long studentId);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.workshop
            WHERE b.id = :id
            AND b.student.id = :studentId
            """)
    Optional<Booking> findOwnedBooking(
            @Param("id") long id,
            @Param("studentId") long studentId);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.student
            WHERE b.workshop.id = :workshopId
            ORDER BY b.bookedAt ASC
            """)
    List<Booking> findWorkshopRegistrations(
            @Param("workshopId") long workshopId);

}