package scit.demo.eventapplication;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import scit.demo.exception.ErrorCode;

@Getter
public enum ApplicationErrorCode implements ErrorCode {

    APPLICATION_NOT_FOUND(
            HttpStatus.NOT_FOUND.value(),
            "APPLICATION_404_1",
            "신청 내역을 찾을 수 없습니다."
    ),

    DUPLICATE_APPLICATION(
            HttpStatus.CONFLICT.value(),
            "APPLICATION_409_1",
            "이미 신청한 행사입니다."
    ),

    INVALID_APPLICATION_STATUS(
            HttpStatus.CONFLICT.value(),
            "APPLICATION_409_2",
            "처리할 수 없는 신청 상태입니다."
    ),

    EVENT_CAPACITY_EXCEEDED(
            HttpStatus.CONFLICT.value(),
            "APPLICATION_409_3",
            "행사 정원이 초과되었습니다."
    );

    private final int status;
    private final String code;
    private final String message;

    ApplicationErrorCode(int status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}