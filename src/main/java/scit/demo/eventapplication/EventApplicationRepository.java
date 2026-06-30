package scit.demo.eventapplication;

import org.springframework.data.jpa.repository.JpaRepository;
import scit.demo.eventapplication.entity.EventApplication;
import scit.demo.eventapplication.entity.EventApplicationStatus;

import java.util.List;

public interface EventApplicationRepository extends JpaRepository<EventApplication, Long> {
    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    long countByStatus(EventApplicationStatus status);

    List<EventApplication> findByEventId(Long eventId);

    long countByEventIdAndStatus(
            Long eventId,
            EventApplicationStatus status);
}
