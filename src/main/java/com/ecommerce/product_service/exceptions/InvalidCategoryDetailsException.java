package com.ecommerce.product_service.exceptions;

import java.io.Serial;

public class InvalidCategoryDetailsException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidCategoryDetailsException(String message) {
        super(message);
    }

    public InvalidCategoryDetailsException(String message, Throwable cause) {
        super(message, cause);
    }
}
