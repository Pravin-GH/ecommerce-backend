package com.ecommerce.user_service.models;

import com.ecommerce.user_service.dtos.UserReqDto;
import com.ecommerce.user_service.dtos.UserResDto;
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
    private boolean isActive = true;

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.PERSIST, targetEntity = UserType.class)
    private UserType status;

    @ManyToMany(mappedBy = "users", fetch = FetchType.EAGER, targetEntity = Role.class, cascade = CascadeType.PERSIST)
    private List<Role> roles;

    public String validateCreateUser() {
        StringBuilder errors = new StringBuilder();
        if(this.email == null || this.email.isEmpty()) {
            errors.append("Email cannot be empty.");
        }
        if(this.password == null || this.password.isEmpty()) {
            errors.append("Password cannot be empty.");
        }

        if((this.firstName == null || this.firstName.isEmpty()) || (this.lastName == null || this.lastName.isEmpty())) {
            errors.append("First name Or last name cannot be empty.");
        }

        return errors.toString();
    }

    public String validateUpdateReplaceUser() {
        StringBuilder errors = new StringBuilder();

        if(this.id == null || this.id < 0) {
            errors.append("User id cannot be null or negative.<br>");
        }

        if(this.email == null || this.email.isEmpty()) {
            errors.append("Email cannot be empty.");
        }

        if((this.firstName == null || this.firstName.isEmpty()) || (this.lastName == null || this.lastName.isEmpty())) {
            errors.append("First name Or last name cannot be empty.");
        }
        return errors.toString();
    }

    public static User fromDto(UserReqDto userReqDto) {
        User user = new User();
        user.firstName = userReqDto.getFirstName();
        user.lastName = userReqDto.getLastName();
        user.email = userReqDto.getEmail();
        user.password = userReqDto.getPassword();
        user.roles = userReqDto.getRoles().stream().map(Role::fromDto).toList();
        return user;
    }

    public UserResDto toDto() {
        UserResDto userResDto = new UserResDto();
        userResDto.setFirstName(this.firstName);
        userResDto.setLastName(this.lastName);
        userResDto.setEmail(this.email);
        userResDto.setPassword(this.password);
        userResDto.setRoles(this.roles.stream().map(Role::toDto).toList());
        return userResDto;
    }
}
