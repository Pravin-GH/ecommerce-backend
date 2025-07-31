package com.ecommerce.user_service.models;

import com.ecommerce.user_service.dtos.RoleReqDto;
import com.ecommerce.user_service.dtos.SignUpUserDto;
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
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private String firstName;
    private String lastName;

//For future use
    private String Address;
    private String City;
    private String State;
    private String ZipCode;

    @Column(nullable = false)
    private String Phone;
    private String profession;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private Boolean isActive = true;

//For email verification
    private Boolean isVerified = false;

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.PERSIST, targetEntity = UserType.class)
    private UserType userType;


    @ManyToMany(fetch = FetchType.EAGER, targetEntity = Role.class, cascade = CascadeType.PERSIST)
    @JoinTable(
            name = "mtm_users_roles",
            joinColumns = @JoinColumn(name = "user_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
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

        if(this.title == null || this.title.isEmpty()) {
            errors.append("Title cannot be empty.");
        }

        if(this.Phone == null || this.Phone.isEmpty()) {
            errors.append("Phone cannot be empty.");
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

        if(this.title == null || this.title.isEmpty()) {
            errors.append("Title cannot be empty.");
        }

        if(this.Phone == null || this.Phone.isEmpty()) {
            errors.append("Phone cannot be empty.");
        }

        return errors.toString();
    }

    public static User fromDto(UserReqDto userReqDto) {
        User user = new User();
        user.firstName = userReqDto.getFirstName();
        user.lastName = userReqDto.getLastName();
        user.email = userReqDto.getEmail();
        user.password = userReqDto.getPassword();
//        user.roles = userReqDto.getRoles().stream().map(Role::fromDto).toList();
        user.roles = List.of(Role.fromDto(userReqDto.getRole()));

        return user;
    }

    public static User fromDto(SignUpUserDto signUpUserDto) {
        User user = new User();
        user.firstName = signUpUserDto.getFirstName();
        user.lastName = signUpUserDto.getLastName();
        user.email = signUpUserDto.getEmail();
        user.password = signUpUserDto.getPassword();
//        user.roles = userReqDto.getRoles().stream().map(Role::fromDto).toList();
        Role role = new Role();
        role.setRoleName(signUpUserDto.getRoleName());
        user.roles = List.of(role);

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
