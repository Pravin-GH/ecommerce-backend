package com.ecommerce.user_service.models;

import lombok.Getter;

@Getter
public enum SignUpRoles {
    CUSTOMER("CUSTOMER");

    private final String role;
    SignUpRoles(String role) {
        this.role = role;
    }
}
