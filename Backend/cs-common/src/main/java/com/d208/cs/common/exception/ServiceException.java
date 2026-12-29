package com.d208.cs.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** 메시지를 사용자에게 그대로 보여 줘도 되는 예외. 그 밖의 예외는 응답에서 메시지를 가린다. */
@Getter
public class ServiceException extends RuntimeException {
    private final HttpStatus status;

    public ServiceException(HttpStatus status, String message) {
        this(status, message, null);
    }

    public ServiceException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    /** 앱이 상태 코드 500으로 구분해 메시지를 보여 주던 업무 오류 */
    public ServiceException(String message) {
        this(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }

    public ServiceException(String message, Throwable cause) {
        this(HttpStatus.INTERNAL_SERVER_ERROR, message, cause);
    }
}
