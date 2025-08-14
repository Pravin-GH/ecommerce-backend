package com.ecommerce.order_service.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Getter
public class BaseException extends RuntimeException {
    private final HttpStatus status;
    private final LocalDateTime timestamp;
    private final String error;

    public BaseException(String message, HttpStatus status, String error) {
        super(message);
        this.status = status;
        this.error = error;
        this.timestamp = LocalDateTime.now();
    }
}
