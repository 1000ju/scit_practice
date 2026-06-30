package scit.demo.feedback;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import scit.demo.feedback.entity.Feedback;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    List<Feedback> findByEventIdOrderByCreatedAtDesc(Long eventId);

    long countByEventId(Long eventId);

    @Query("select coalesce(avg(f.rating), 0) from Feedback f")
    double getAverageRating();

    @Query("select coalesce(avg(f.rating), 0) from Feedback f where f.event.id = :eventId")
    double getAverageRatingByEventId(Long eventId);
}
