package com.ecommerce.user_service.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter

@Entity(name = "user_status")
public class UserType extends BaseModel {
    @Column(unique = true, nullable = false)
    private String status;

//    @Column(nullable = false)
    private String description;

    @ManyToOne(optional = false)
    private Role roleType;
}
