package scit.demo.feedback.entity;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import scit.demo.exception.ErrorCode;

@Getter
public enum FeedbackErrorCode implements ErrorCode {

    NOT_ATTENDED(
            HttpStatus.FORBIDDEN.value(),
            "FEEDBACK_403_1",
            "출석한 사용자만 피드백을 작성할 수 있습니다."
    ),

    DUPLICATE_FEEDBACK(
            HttpStatus.CONFLICT.value(),
            "FEEDBACK_409_1",
            "이미 해당 행사에 피드백을 작성했습니다."
    );

    private final int status;
    private final String code;
    private final String message;

    FeedbackErrorCode(int status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}