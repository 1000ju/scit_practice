package scit.demo.feedback.dto;

import scit.demo.feedback.entity.Feedback;

import java.time.LocalDateTime;

public record FeedbackResponse(
        Long feedbackId,
        String userName,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {

    public static FeedbackResponse from(Feedback feedback) {
        return new FeedbackResponse(
                feedback.getId(),
                feedback.getUser().getName(),
                feedback.getRating(),
                feedback.getComment(),
                feedback.getCreatedAt()
        );
    }
}