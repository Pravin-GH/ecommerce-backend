package com.ecommerce.user_service.exceptions;

public class InvalidUserDetailsException extends Exception {
    public InvalidUserDetailsException(String message) {
        super(message);
    }
}
