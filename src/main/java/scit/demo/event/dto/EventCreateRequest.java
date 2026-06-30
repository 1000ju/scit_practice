package scit.demo.event.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record EventCreateRequest(

        @NotBlank(message = "행사 제목은 필수입니다.")
        @Size(max = 200, message = "행사 제목은 200자 이하여야 합니다.")
        String title,

        @Size(max = 2000, message = "행사 설명은 2000자 이하여야 합니다.")
        String description,

        @NotBlank(message = "행사 장소는 필수입니다.")
        @Size(max = 255, message = "행사 장소는 255자 이하여야 합니다.")
        String location,

        @NotNull(message = "행사 날짜는 필수입니다.")
        @Future(message = "행사 날짜는 현재 이후여야 합니다.")
        LocalDateTime eventDate,

        @Positive(message = "행사 정원은 1명 이상이어야 합니다.")
        int capacity
) {
}