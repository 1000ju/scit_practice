package scit.demo.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FeedbackCreateRequest(

        @Schema(description = "만족도 점수", example = "5")
        @NotNull(message = "만족도는 필수입니다.")
        @Min(value = 1, message = "만족도는 1점 이상이어야 합니다.")
        @Max(value = 5, message = "만족도는 5점 이하여야 합니다.")
        Integer rating,

        @Schema(description = "피드백 의견", example = "행사가 유익했습니다.")
        @Size(max = 2000, message = "의견은 2000자 이하여야 합니다.")
        String comment
) {
}