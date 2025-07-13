package com.ecommerce.product_service.exceptions;

import java.io.Serial;

public class InvalidProductDetailsException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidProductDetailsException(String message) {
        super(message);
    }

    public InvalidProductDetailsException(String message, Throwable cause) {
        super(message, cause);
    }
}
