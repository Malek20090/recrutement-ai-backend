package com.stage.recrutementaibackend.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;
    private final String field;

    public BusinessException(HttpStatus status, String errorCode, String message) {
        this(status, errorCode, message, null);
    }

    public BusinessException(
            HttpStatus status,
            String errorCode,
            String message,
            String field
    ) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
        this.field = field;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getField() {
        return field;
    }
}
