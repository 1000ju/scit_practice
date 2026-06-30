package scit.demo.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import scit.demo.attendance.entity.Attendance;
import scit.demo.attendance.entity.AttendanceStatus;

import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByEventApplicationId(Long eventApplicationId);

    boolean existsByEventApplication_User_IdAndEventApplication_Event_IdAndStatus(
            Long userId,
            Long eventId,
            AttendanceStatus status
    );

    long countByStatus(AttendanceStatus status);

    long countByEventApplication_Event_IdAndStatus(
            Long eventId,
            AttendanceStatus status
    );
}
