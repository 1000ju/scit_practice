package scit.demo.event;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scit.demo.event.entity.Event;
import scit.demo.event.entity.EventErrorCode;
import scit.demo.event.entity.EventStatus;
import scit.demo.exception.BusinessException;
import scit.demo.login.AuthErrorCode;
import scit.demo.login.UserRepository;
import scit.demo.login.entity.User;
import scit.demo.event.dto.EventCreateRequest;
import scit.demo.event.dto.EventListResponse;
import scit.demo.event.dto.EventResponse;
import scit.demo.event.dto.EventUpdateRequest;
import scit.demo.eventapplication.EventApplicationRepository;
import scit.demo.eventapplication.entity.EventApplicationStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EventApplicationRepository eventApplicationRepository;

    @Transactional
    public EventResponse createEvent(
            EventCreateRequest request,
            String userEmail
    ) {
        User createdBy = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new BusinessException(
                                AuthErrorCode.USER_NOT_FOUND
                        )
                );

        Event event = new Event(
                request.title(),
                request.description(),
                request.location(),
                request.eventDate(),
                request.capacity(),
                createdBy
        );

        Event savedEvent = eventRepository.save(event);

        return EventResponse.from(savedEvent);
    }

    public List<EventListResponse> getEvents() {
        return eventRepository
                .findAllByStatusNotOrderByEventDateAsc(EventStatus.DELETED)
                .stream()
                .map(event -> EventListResponse.from(
                        event,
                        countApprovedApplications(event.getId())
                ))
                .toList();
    }

    public EventResponse getEvent(Long eventId) {
        Event event = getActiveEvent(eventId);

        return EventResponse.from(event,  countApprovedApplications(event.getId()));
    }

    @Transactional
    public EventResponse updateEvent(
            Long eventId,
            EventUpdateRequest request
    ) {
        Event event = getActiveEvent(eventId);

        event.update(
                request.title(),
                request.description(),
                request.location(),
                request.eventDate(),
                request.capacity()
        );

        // @PreUpdate를 실행해 updatedAt을 응답에 반영
        eventRepository.flush();



        return EventResponse.from(event, countApprovedApplications(event.getId()));
    }

    @Transactional
    public void deleteEvent(Long eventId) {
        Event event = getActiveEvent(eventId);

        event.delete();
    }

    private Event getActiveEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new BusinessException(
                                EventErrorCode.EVENT_NOT_FOUND
                        )
                );

        if (event.getStatus() == EventStatus.DELETED) {
            throw new BusinessException(
                    EventErrorCode.EVENT_ALREADY_DELETED
            );
        }

        return event;
    }

    private long countApprovedApplications(Long eventId) {
        return eventApplicationRepository.countByEventIdAndStatus(
                eventId,
                EventApplicationStatus.APPROVED
        );
    }
}