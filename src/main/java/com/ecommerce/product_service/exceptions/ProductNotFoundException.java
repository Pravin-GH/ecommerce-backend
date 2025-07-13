package com.ecommerce.product_service.exceptions;

import java.io.Serial;

public class ProductNotFoundException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public ProductNotFoundException(String message) {
        super(message);
    }

    public ProductNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
