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

    List<Workshop> findByCategoryIgnoreCaseOrderByIdAsc(String category);
    List<Workshop> findByPresenterIgnoreCaseOrderByIdAsc(String presenter);
    List<Workshop> findByTitleContainingIgnoreCaseOrderByIdAsc(String title);
    List<Workshop> findByCategoryIgnoreCaseAndPresenterIgnoreCaseOrderByIdAsc(String category, String presenter);
    List<Workshop> findByCategoryIgnoreCaseAndTitleContainingIgnoreCaseOrderByIdAsc(String category, String title);
    List<Workshop> findByPresenterIgnoreCaseAndTitleContainingIgnoreCaseOrderByIdAsc(String presenter, String title);
    List<Workshop> findByCategoryIgnoreCaseAndPresenterIgnoreCaseAndTitleContainingIgnoreCaseOrderByIdAsc(String category, String presenter, String title);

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