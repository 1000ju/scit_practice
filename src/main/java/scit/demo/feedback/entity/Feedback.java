package scit.demo.feedback.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import scit.demo.event.entity.Event;
import scit.demo.login.entity.User;

import java.time.LocalDateTime;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "feedbacks",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_feedback_user_event",
                        columnNames = {"user_id", "event_id"}
                )
        }
)
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 피드백 작성자
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 피드백 대상 행사
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    // 만족도 1~5
    @Column(nullable = false)
    private int rating;

    // 의견
    @Column(columnDefinition = "TEXT")
    private String comment;

    // 작성 시각
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private Feedback(
            User user,
            Event event,
            int rating,
            String comment
    ) {
        this.user = user;
        this.event = event;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }

    public static Feedback create(
            User user,
            Event event,
            int rating,
            String comment
    ) {
        return new Feedback(user, event, rating, comment);
    }
}