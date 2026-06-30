package scit.demo.event.dto;

import scit.demo.event.entity.Event;
import scit.demo.event.entity.EventStatus;

import java.time.LocalDateTime;

public record EventListResponse(
        Long id,
        String title,
        String location,
        LocalDateTime eventDate,
        int capacity,
        EventStatus status,
        long currentApplicationCount
) {

    public static EventListResponse from(Event event) {
        return from(event, 0L);
    }

    public static EventListResponse from(
            Event event,
            long currentApplicationCount
    ) {
        return new EventListResponse(
                event.getId(),
                event.getTitle(),
                event.getLocation(),
                event.getEventDate(),
                event.getCapacity(),
                event.getStatus(),
                currentApplicationCount
        );
    }
}