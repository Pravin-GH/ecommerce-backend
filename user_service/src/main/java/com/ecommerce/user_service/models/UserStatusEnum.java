package com.ecommerce.user_service.models;

import jakarta.persistence.Entity;
import lombok.Getter;

@Getter
//@Entity(name = "user_status_enum")
public enum UserStatusEnum {
    ACTIVE("ACTIVE"), INACTIVE("INACTIVE"), VERIFIED("VERIFIED"), UNVERIFIED("UNVERIFIED");

    private String status;
    UserStatusEnum(String status) {
        this.status = status;
    }
}
