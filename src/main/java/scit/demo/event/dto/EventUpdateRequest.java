package scit.demo.event.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record EventUpdateRequest(

        @Pattern(
                regexp = ".*\\S.*",
                message = "행사 제목은 공백일 수 없습니다."
        )
        @Size(max = 200, message = "행사 제목은 200자 이하여야 합니다.")
        String title,

        @Size(max = 2000, message = "행사 설명은 2000자 이하여야 합니다.")
        String description,

        @Pattern(
                regexp = ".*\\S.*",
                message = "행사 장소는 공백일 수 없습니다."
        )
        @Size(max = 255, message = "행사 장소는 255자 이하여야 합니다.")
        String location,

        @Future(message = "행사 날짜는 현재 이후여야 합니다.")
        LocalDateTime eventDate,

        @Positive(message = "행사 정원은 1명 이상이어야 합니다.")
        Integer capacity
        // capacity는 int가 아니라 Integer를 사용해야 합니다.
        // null이면 수정하지 않았다는 의미이기 때문입니다.
) {
}