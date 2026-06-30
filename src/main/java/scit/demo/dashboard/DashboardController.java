package scit.demo.dashboard;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import scit.demo.dashboard.dto.DashboardResponse;
import scit.demo.dashboard.dto.EventDashboardResponse;

@Tag(name = "대시보드", description = "전체 및 행사별 운영 통계 조회 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(
            summary = "전체 대시보드 조회",
            description = """
                    관리자가 전체 행사 운영 현황을 조회합니다.
                    
                    지표:
                    - 전체 행사 수
                    - 전체 신청 수
                    - 승인 대기 수
                    - 승인 수
                    - 반려 수
                    - 출석 수
                    - 결석 수
                    - 출석률
                    - 피드백 수
                    - 평균 만족도
                    """
    )
    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return dashboardService.getDashboard();
    }

    @Operation(
            summary = "행사별 대시보드 조회",
            description = """
                    관리자가 특정 행사 하나의 운영 결과를 조회합니다.
                    
                    지표:
                    - 행사 ID
                    - 행사명
                    - 정원
                    - 전체 신청 수
                    - 승인 대기 수
                    - 승인 수
                    - 반려 수
                    - 출석 수
                    - 결석 수
                    - 출석률
                    - 피드백 수
                    - 평균 만족도
                    """
    )
    @GetMapping("/events/{eventId}/dashboard")
    public EventDashboardResponse getEventDashboard(
            @PathVariable Long eventId
    ) {
        return dashboardService.getEventDashboard(eventId);
    }
}