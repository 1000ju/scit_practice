package scit.demo.refreshtoken;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import scit.demo.exception.ErrorCode;

@Getter
public enum RefreshTokenErrorCode implements ErrorCode {

    REFRESH_TOKEN_NOT_FOUND(HttpStatus.UNAUTHORIZED.value(), "REFRESH_401_1", "Refresh Token을 찾을 수 없습니다."),
    REFRESH_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED.value(), "REFRESH_401_2", "Refresh Token이 만료되었습니다."),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED.value(), "REFRESH_401_3", "유효하지 않은 Refresh Token입니다.");

    private final int status;
    private final String code;
    private final String message;

    RefreshTokenErrorCode(int status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}
