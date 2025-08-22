package com.ecommerce.order_service.exceptions;

public class InvalidDetailsException extends Exception {
    public InvalidDetailsException(String message) {
        super(message);
    }
}
