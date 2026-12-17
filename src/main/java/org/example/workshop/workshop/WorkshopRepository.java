package org.example.workshop.workshop;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    boolean existsByTitleIgnoreCaseAndCategoryIgnoreCaseAndPresenterIgnoreCase(String title, String category, String presenter);

    List<Workshop> findByCategoryContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(String category, LocalDateTime startTime);
    List<Workshop> findByPresenterContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(String presenter, LocalDateTime startTime);
    List<Workshop> findByTitleContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(String title, LocalDateTime startTime);
    List<Workshop> findByCategoryContainingIgnoreCaseAndPresenterContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(String category, String presenter, LocalDateTime startTime);
    List<Workshop> findByCategoryContainingIgnoreCaseAndTitleContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(String category, String title, LocalDateTime startTime);
    List<Workshop> findByPresenterContainingIgnoreCaseAndTitleContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(String presenter, String title, LocalDateTime startTime);
    List<Workshop> findByCategoryContainingIgnoreCaseAndPresenterContainingIgnoreCaseAndTitleContainingIgnoreCaseAndStartTimeAfterOrderByStartTimeAsc(String category, String presenter, String title, LocalDateTime startTime);

    // Find upcoming workshops
    List<Workshop> findByStartTimeAfterOrderByStartTimeAsc(
            LocalDateTime startTime
    );

    // Lock the workshop to prevent overbooking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Workshop w WHERE w.id = :id")
    Optional<Workshop> findByIdForUpdate(
            @Param("id") long id
    );
}