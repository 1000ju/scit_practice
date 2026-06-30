package scit.demo.event.entity;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import scit.demo.exception.ErrorCode;

@Getter
public enum EventErrorCode implements ErrorCode {

    EVENT_NOT_FOUND(HttpStatus.NOT_FOUND.value(), "EVENT_404_1", "행사를 찾을 수 없습니다."),
    EVENT_ALREADY_DELETED(HttpStatus.CONFLICT.value(), "EVENT_409_1", "이미 삭제된 행사입니다.");

    private final int status;
    private final String code;
    private final String message;

    EventErrorCode(int status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}