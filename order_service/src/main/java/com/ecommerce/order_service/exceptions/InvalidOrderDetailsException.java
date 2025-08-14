package com.ecommerce.order_service.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidOrderDetailsException extends BaseException {
    public InvalidOrderDetailsException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "INVALID_ORDER_DETAILS");
    }

    public InvalidOrderDetailsException(String message, Throwable cause) {
        super(message, HttpStatus.BAD_REQUEST, "INVALID_ORDER_DETAILS");
    }
}
