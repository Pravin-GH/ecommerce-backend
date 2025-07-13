package com.ecommerce.product_service.exceptions;

import java.io.Serial;

public class CategoryNotFoundException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public CategoryNotFoundException(String message) {
        super(message);
    }

    public CategoryNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
