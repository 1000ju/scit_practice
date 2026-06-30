package scit.demo.feedback;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import scit.demo.feedback.dto.FeedbackCreateRequest;
import scit.demo.feedback.dto.FeedbackResponse;

import java.util.List;

@Tag(name = "피드백", description = "행사 피드백 작성 및 조회 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/events")
public class FeedbackController {

    private final FeedbackService feedbackService;

    @Operation(
            summary = "피드백 작성",
            description = """
                    출석한 사용자가 행사에 대한 피드백을 작성합니다.
                    
                    - 출석 처리된 사용자만 작성할 수 있습니다.
                    - 한 사용자는 같은 행사에 피드백을 1회만 작성할 수 있습니다.
                    - rating은 1~5 사이만 허용됩니다.
                    """
    )
    @PostMapping("/{eventId}/feedbacks")
    @ResponseStatus(HttpStatus.CREATED)
    public FeedbackResponse createFeedback(
            @PathVariable Long eventId,
            @Valid @RequestBody FeedbackCreateRequest request,
            Authentication authentication
    ) {
        return feedbackService.createFeedback(
                eventId,
                authentication.getName(),
                request
        );
    }

    @Operation(
            summary = "행사별 피드백 조회",
            description = """
                    관리자가 특정 행사에 작성된 피드백 목록을 조회합니다.
                    
                    응답 필드:
                    - feedbackId
                    - userName
                    - rating
                    - comment
                    - createdAt
                    """
    )
    @GetMapping("/{eventId}/feedbacks")
    public List<FeedbackResponse> getFeedbacks(
            @PathVariable Long eventId
    ) {
        return feedbackService.getFeedbacks(eventId);
    }
}