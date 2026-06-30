package scit.demo.eventapplication.dto;

import scit.demo.eventapplication.entity.EventApplication;
import scit.demo.eventapplication.entity.EventApplicationStatus;

import java.time.LocalDateTime;

//행사 신청 내역을 반환할 때
//POST /api/events/{eventId}/applications
//GET /api/events/{eventId}/applications
//PATCH /api/applications/{applicationId}/approve
//PATCH /api/applications/{applicationId}/reject
public record EventApplicationResponse(
        Long applicationId,
        Long eventId,
        String eventTitle,
        Long userId,
        String userName,
        EventApplicationStatus status,
        LocalDateTime appliedAt,
        LocalDateTime processedAt
) {

    public static EventApplicationResponse from(EventApplication application) {
        return new EventApplicationResponse(
                application.getId(),
                application.getEvent().getId(),
                application.getEvent().getTitle(),
                application.getUser().getId(),
                application.getUser().getName(),
                application.getStatus(),
                application.getAppliedAt(),
                application.getProcessedAt()
        );
    }
}