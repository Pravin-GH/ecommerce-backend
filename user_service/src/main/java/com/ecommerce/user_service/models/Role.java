package com.ecommerce.user_service.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "roles")
public class Role extends BaseModel {
    @Column(unique = true, nullable = false)
    private String roleName;
    private String roleDescription;
    private String roleType;
    private boolean isActive;
}
