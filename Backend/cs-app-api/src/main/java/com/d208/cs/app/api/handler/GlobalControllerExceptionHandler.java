package com.d208.cs.app.api.handler;

import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.util.network.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.NoSuchElementException;

/** 응답에는 ServiceException의 메시지와 고정 문구만 내보내고, 자세한 원인은 로그에만 남긴다. */
@Slf4j
@RestControllerAdvice
public class GlobalControllerExceptionHandler {

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<ErrorResponse> serviceException(ServiceException e) {
        if (e.getCause() != null) {
            log.error("{}", e.getMessage(), e);
        } else {
            log.warn("{} {}", e.getStatus().value(), e.getMessage());
        }
        return ErrorResponse.toResponseEntity(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> noHandlerFoundException(Exception e) {
        return respond(HttpStatus.NOT_FOUND, "존재하지 않는 주소입니다", e);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestPartException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> badRequestException(Exception e) {
        return respond(HttpStatus.BAD_REQUEST, "요청 형식이 올바르지 않습니다", e);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> methodArgumentNotValidException(MethodArgumentNotValidException e) {
        // 메시지는 DTO의 검증 어노테이션에 적은 문구
        String message = e.getBindingResult().getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .findFirst()
                .orElse("요청 값이 올바르지 않습니다");
        return respond(HttpStatus.BAD_REQUEST, message, e);
    }

    /** 목록으로 받는 본문은 항목마다 검증하며 예외의 종류가 다르다. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handlerMethodValidationException(HandlerMethodValidationException e) {
        String message = e.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .findFirst()
                .orElse("요청 값이 올바르지 않습니다");
        return respond(HttpStatus.BAD_REQUEST, message, e);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> httpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        return respond(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식입니다", e);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> httpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e) {
        return respond(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "지원하지 않는 요청 형식입니다", e);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> multipartException(MultipartException e) {
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "파일을 처리할 수 없습니다. 파일 크기를 확인해 주세요", e);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> userNotFoundException(UsernameNotFoundException e) {
        return respond(HttpStatus.BAD_REQUEST, "사용자를 찾을 수 없습니다", e);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> noSuchElementException(NoSuchElementException e) {
        return respond(HttpStatus.NOT_FOUND, "요청한 데이터를 찾을 수 없습니다", e);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> exception(Exception e) {
        log.error("처리하지 못한 예외", e);
        return ErrorResponse.toResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다. 잠시 후 다시 시도해 주세요");
    }

    // 예외 메시지에 요청 본문의 일부가 들어 있을 수 있어 종류만 기록한다
    private ResponseEntity<ErrorResponse> respond(HttpStatus status, String message, Exception e) {
        log.warn("{} {}", status.value(), e.getClass().getSimpleName());
        return ErrorResponse.toResponseEntity(status, message);
    }
}
