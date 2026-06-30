package scit.demo.eventapplication.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import scit.demo.event.entity.Event;
import scit.demo.eventapplication.ApplicationErrorCode;
import scit.demo.exception.BusinessException;
import scit.demo.login.entity.User;

import java.time.LocalDateTime;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "event_applications",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_event_application_user_event",
                        columnNames = {"user_id", "event_id"}
                )
        }
)
public class EventApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 신청한 사용자
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 신청 대상 행사
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    // 신청 상태: PENDING, APPROVED, REJECTED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventApplicationStatus status;

    // 신청 시각
    @Column(nullable = false)
    private LocalDateTime appliedAt;

    // 승인/반려 처리 시각
    private LocalDateTime processedAt;

    private EventApplication(User user, Event event) {
        this.user = user;
        this.event = event;
        this.status = EventApplicationStatus.PENDING;
        this.appliedAt = LocalDateTime.now();
    }




    public static EventApplication create(User user, Event event) {
        return new EventApplication(user, event);
    }

    public void approve() {
        validatePending();

        this.status = EventApplicationStatus.APPROVED;
        this.processedAt = LocalDateTime.now();
    }

    public void reject() {
        validatePending();

        this.status = EventApplicationStatus.REJECTED;
        this.processedAt = LocalDateTime.now();
    }

    public boolean isPending() {
        return this.status == EventApplicationStatus.PENDING;
    }

    private void validatePending() {
        if (!isPending()) {
            throw new BusinessException(ApplicationErrorCode.INVALID_APPLICATION_STATUS);
        }
    }
}