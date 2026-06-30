package scit.demo.event.dto;

import scit.demo.event.entity.Event;
import scit.demo.event.entity.EventStatus;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String title,
        String description,
        String location,
        LocalDateTime eventDate,
        int capacity,
        EventStatus status,
        String createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        long currentApplicationCount
) {

    public static EventResponse from(Event event) {
        return from(event, 0L);
    }

    public static EventResponse from(
            Event event,
            long currentApplicationCount
    ) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getLocation(),
                event.getEventDate(),
                event.getCapacity(),
                event.getStatus(),
                event.getCreatedBy().getName(),
                event.getCreatedAt(),
                event.getUpdatedAt(),

                // 나중에 EventApplication 같은 신청 엔티티를 구현하면
                // Repository에서 실제 신청자 수를 조회해서 전달합니다.
                currentApplicationCount
        );
    }
}