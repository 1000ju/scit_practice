package scit.demo.eventapplication;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
// HTTP 응답 상태 코드를 지정할 때 사용
import org.springframework.http.HttpStatus;
// 현재 로그인한 사용자 정보를 가져올 때 사용
import org.springframework.security.core.Authentication;
// @RestController, @RequestMapping, @PostMapping 등 웹 API 어노테이션 사용
import org.springframework.web.bind.annotation.*;
// 신청 API 응답 DTO
import scit.demo.eventapplication.dto.EventApplicationResponse;
import java.util.List;

@Tag(name = "행사 신청", description = "행사 신청, 신청자 목록 조회, 승인 및 반려 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class EventApplicationController {

    private final EventApplicationService eventApplicationService;

    // 행사 신청 API
    @Operation(summary = "행사 신청", description = "로그인한 사용자가 특정 행사에 신청합니다.")
    @PostMapping("/events/{eventId}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public EventApplicationResponse apply(
            @PathVariable Long eventId,
            Authentication authentication
    ) {
        return eventApplicationService.apply(
                eventId,
                authentication.getName()
        );
    }


    // 특정 행사 신청자 목록 조회 API
    @Operation(summary = "신청자 목록 조회", description = "관리자가 특정 행사의 신청자 목록을 조회합니다.")
    @GetMapping("/events/{eventId}/applications")
    public List<EventApplicationResponse> getApplications(
            @PathVariable Long eventId
    ) {
        return eventApplicationService.getApplications(eventId);
    }

    // 신청 승인 API
    @Operation(summary = "신청 승인", description = "관리자가 대기 중인 행사 신청을 승인합니다.")
    @PatchMapping("/applications/{applicationId}/approve")
    public EventApplicationResponse approve(
            @PathVariable Long applicationId
    ) {
        return eventApplicationService.approve(applicationId);
    }

    // 신청 반려 API
    @Operation(summary = "신청 반려", description = "관리자가 대기 중인 행사 신청을 반려합니다.")
    @PatchMapping("/applications/{applicationId}/reject")
    public EventApplicationResponse reject(
            @PathVariable Long applicationId
    ) {
        return eventApplicationService.reject(applicationId);
    }
}