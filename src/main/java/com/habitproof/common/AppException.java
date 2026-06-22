package com.habitproof.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Runtime exception carrying HTTP status and application error code.
 * Caught by GlobalExceptionHandler to produce consistent error responses.
 */
@Getter
public class AppException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public AppException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status    = status;
        this.errorCode = errorCode;
    }

    // Convenience factories
    public static AppException badRequest(String errorCode, String message) {
        return new AppException(HttpStatus.BAD_REQUEST, errorCode, message);
    }

    public static AppException notFound(String errorCode, String message) {
        return new AppException(HttpStatus.NOT_FOUND, errorCode, message);
    }

    public static AppException conflict(String errorCode, String message) {
        return new AppException(HttpStatus.CONFLICT, errorCode, message);
    }

    public static AppException unauthorized(String errorCode, String message) {
        return new AppException(HttpStatus.UNAUTHORIZED, errorCode, message);
    }

    public static AppException forbidden(String errorCode, String message) {
        return new AppException(HttpStatus.FORBIDDEN, errorCode, message);
    }

    public static AppException serviceUnavailable(String errorCode, String message) {
        return new AppException(HttpStatus.SERVICE_UNAVAILABLE, errorCode, message);
    }

    public static AppException unprocessable(String errorCode, String message) {
        return new AppException(HttpStatus.UNPROCESSABLE_ENTITY, errorCode, message);
    }
}
