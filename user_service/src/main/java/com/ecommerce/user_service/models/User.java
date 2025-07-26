package com.ecommerce.user_service.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Entity(name = "users")
public class User extends BaseModel {
    private String firstName;
    private String lastName;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(nullable = false)
    private String password;
    private boolean isActive;

    @ManyToMany(mappedBy = "users", fetch = FetchType.EAGER, targetEntity = Role.class, cascade = CascadeType.PERSIST)
    private List<Role> roles;
}
