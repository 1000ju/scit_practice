package scit.demo.attendance;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import scit.demo.attendance.dto.AttendanceUpdateRequest;

@Tag(name = "출석", description = "승인된 행사 신청자의 출석/결석 처리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/applications")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @Operation(
            summary = "출석/결석 처리",
            description = """
                    관리자가 승인된 행사 신청자의 출석 여부를 처리합니다.
                    
                    - APPROVED 상태의 신청자만 출석 처리할 수 있습니다.
                    - PENDING, REJECTED 상태는 출석 처리할 수 없습니다.
                    - 기존 출석 정보가 있으면 수정합니다.
                    - 기존 출석 정보가 없으면 새로 생성합니다.
                    - status 값은 ATTENDED 또는 ABSENT입니다.
                    """
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/{applicationId}/attendance")
    public ResponseEntity<Void> updateAttendance(
            @PathVariable Long applicationId,
            @Valid @RequestBody AttendanceUpdateRequest request
    ) {
        attendanceService.updateAttendance(applicationId, request);

        return ResponseEntity.noContent().build();
    }
}