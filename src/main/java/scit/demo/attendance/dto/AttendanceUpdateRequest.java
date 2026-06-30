package scit.demo.attendance.dto;

import jakarta.validation.constraints.NotNull;
import scit.demo.attendance.entity.AttendanceStatus;

public record AttendanceUpdateRequest(
        @NotNull(message = "출석 상태는 필수입니다.")
        AttendanceStatus status
) {
}