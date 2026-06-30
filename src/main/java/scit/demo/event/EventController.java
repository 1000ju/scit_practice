package scit.demo.event;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import scit.demo.event.dto.EventCreateRequest;
import scit.demo.event.dto.EventListResponse;
import scit.demo.event.dto.EventResponse;
import scit.demo.event.dto.EventUpdateRequest;

import java.util.List;

import static scit.demo._config.SwaggerConfig.SECURITY_SCHEME_NAME;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse createEvent(
            @Valid @RequestBody EventCreateRequest request,
            Authentication authentication
    ) {
        return eventService.createEvent(
                request,
                authentication.getName()
        );
    }

    @GetMapping("/list")
    public List<EventListResponse> getEvents() {
        return eventService.getEvents();
    }


    @GetMapping("/{eventId}")
    public EventResponse getEvent(
            @PathVariable Long eventId
    ) {
        return eventService.getEvent(eventId);
    }

    @SecurityRequirement(name = SECURITY_SCHEME_NAME)
    //현재 SwaggerConfig에 전역 SecurityRequirement를 추가했는데, 애만 안되서 임의로 추가해둠
    @PatchMapping("/{eventId}")
    public EventResponse updateEvent(
            @PathVariable Long eventId,
            @Valid @RequestBody EventUpdateRequest request
    ) {
        return eventService.updateEvent(eventId, request);
    }

    @DeleteMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvent(
            @PathVariable Long eventId
    ) {
        eventService.deleteEvent(eventId);
    }
}