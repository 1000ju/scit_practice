package scit.demo.login;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import scit.demo.exception.ErrorCode;

@Getter
public enum AuthErrorCode implements ErrorCode {

    DUPLICATED_EMAIL(HttpStatus.CONFLICT.value(), "AUTH_409", "이미 사용 중인 이메일입니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "AUTH_404", "사용자를 찾을 수 없습니다."),
    INVALID_PASSWORD(HttpStatus.UNAUTHORIZED.value(), "AUTH_401_1", "비밀번호가 올바르지 않습니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED.value(), "AUTH_401_2", "accessToken이 올바르지 않습니다."),;

    private final int status;
    private final String code;
    private final String message;

    AuthErrorCode(int status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}