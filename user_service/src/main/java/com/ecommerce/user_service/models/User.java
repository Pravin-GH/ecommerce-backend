package com.ecommerce.user_service.models;

import com.ecommerce.user_service.dtos.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "users")
public class User extends BaseModel {
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private String firstName;
    private String lastName;

//For future use
//    private String Address;
//    private String City;
//    private String State;
//    private String ZipCode;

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


    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH}, fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @JsonIgnoreProperties({"users", "hibernateLazyInitializer", "handler"}) // Prevent infinite recursion
    private List<Role> roles = new ArrayList<>();

    // Changed: single address per user. Inverse side of 1:1; owned by UserAddress.user via FK user_id
    @OneToOne(mappedBy = "user", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE}, fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private UserAddress address;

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
        user.title = signUpUserDto.getTitle();
        user.firstName = signUpUserDto.getFirstName();
        user.lastName = signUpUserDto.getLastName();
        user.Phone = signUpUserDto.getPhone();
        user.email = signUpUserDto.getEmail();
        user.password = signUpUserDto.getPassword();
        Role role = new Role();
        role.setRoleName(SignUpRoles.CUSTOMER.getRole());
        user.roles = List.of(role);

        // Removed legacy string address fields. If needed, build a UserAddress here
        // from signUpUserDto and add to user.addresses.

        user.profession = signUpUserDto.getProfession();
        return user;
    }

    public UserResDto toDto() {
        UserResDto userResDto = new UserResDto();
        userResDto.setId(this.id);
        userResDto.setTitle(this.title);
        userResDto.setFirstName(this.firstName);
        userResDto.setLastName(this.lastName);
        userResDto.setPhone(this.Phone);
        userResDto.setEmail(this.email);
        userResDto.setPassword(this.password);

//STACK OVERFLOW
//        userResDto.setRoles(this.roles.stream().map(Role::toDto).toList());
        // Safely convert roles to DTOs
        if (this.roles != null) {
            List<RoleResDto> roleDtos = new ArrayList<>();
            for (Role role : this.roles) {
                RoleResDto roleDto = role.toDto();

//                RoleResDto roleDto = new RoleResDto();
//                roleDto.setId(role.getId());
//                roleDto.setRoleName(role.getRoleName());
//                roleDto.setRoleDescription(role.getRoleDescription());
//                roleDto.setIsActive(role.getIsActive());
                roleDtos.add(roleDto);
            }
            userResDto.setRoles(roleDtos);
        } else {
            userResDto.setRoles(Collections.emptyList());
        }

        // Single AddressDto mapping
        if (this.address != null) {
            userResDto.setAddress(AddressDto.fromEntity(this.address));
        } else {
            userResDto.setAddress(null);
        }

        userResDto.setProfession(this.profession);
        return userResDto;
    }

    // Minimal helpers for safe display (reuse approach from UserAddress)
    private String safeName(Object o) {
        try { return (String) o.getClass().getMethod("getName").invoke(o); }
        catch (Exception ignore) { return null; }
    }
}
