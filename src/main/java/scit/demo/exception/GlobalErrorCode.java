package scit.demo.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import scit.demo.exception.ErrorCode;

@Getter
public enum GlobalErrorCode implements ErrorCode {

    INVALID_INPUT(HttpStatus.BAD_REQUEST.value(), "GLOBAL_400", "잘못된 요청입니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED.value(), "GLOBAL_405", "지원하지 않는 HTTP 메서드입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR.value(), "GLOBAL_500", "서버 내부 오류입니다.");

    private final int status;
    private final String code;
    private final String message;

    GlobalErrorCode(int status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}