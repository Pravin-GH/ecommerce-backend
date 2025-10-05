package com.ecommerce.user_service.models;

import com.ecommerce.user_service.dtos.*;
import com.ecommerce.user_service.mappers.AddressMapper;
import com.ecommerce.user_service.models.ref_model.AddressType;
import com.ecommerce.user_service.models.ref_model.City;
import com.ecommerce.user_service.models.ref_model.Country;
import com.ecommerce.user_service.models.ref_model.PinCode;
import com.ecommerce.user_service.models.ref_model.State;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "users")
public class User extends BaseModel implements UserDetails {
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
    @OneToOne(mappedBy = "user", cascade = {CascadeType.ALL}, fetch = FetchType.LAZY, orphanRemoval = true)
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
        user.id = userReqDto.getId();
        user.title = userReqDto.getTitle();
        user.Phone = userReqDto.getPhone();

        user.firstName = userReqDto.getFirstName();
        user.lastName = userReqDto.getLastName();
        user.email = userReqDto.getEmail();
        user.password = userReqDto.getPassword();
//        user.roles = userReqDto.getRoles().stream().map(Role::fromDto).toList();
        user.roles = List.of(Role.fromDto(userReqDto.getRole()));
        user.profession = userReqDto.getProfession();
        user.address = AddressMapper.toEntity(userReqDto.getAddress());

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
        user.roles = new java.util.ArrayList<>(java.util.List.of(role)); // ensure mutable for JPA

        // Build and attach address from CreateAddressDto (if present)
        CreateAddressDto createAddrDto = signUpUserDto.getCreateAddress();
        if (createAddrDto != null) {
            UserAddress addr = AddressMapper.toEntity(createAddrDto);
            // Fill safe fallbacks
            if (addr.getName() == null || addr.getName().isBlank()) {
                String fullName = ((user.firstName != null ? user.firstName : "") + " " + (user.lastName != null ? user.lastName : "")).trim();
                addr.setName(fullName);
            }
            if (addr.getPhone() == null || addr.getPhone().isBlank()) {
                addr.setPhone(user.Phone);
            }
            if (addr.getAddressType() == null) {
                addr.setAddressType(AddressType.BOTH);
            }
            // Link both sides
            addr.setUser(user);     // owning side
            user.setAddress(addr);  // inverse side
        }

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

    // Bi-directional helper to keep both sides in sync
    public void setAddress(UserAddress address) {
        this.address = address;
        if (address != null && address.getUser() != this) {
            address.setUser(this);
        }
    }

    @PrePersist
    @PreUpdate
    private void syncAddressLink() {
        if (this.address != null && this.address.getUser() != this) {
            this.address.setUser(this);
        }
    }

    // Minimal helpers for safe display (reuse approach from UserAddress)
    private String safeName(Object o) {
        try { return (String) o.getClass().getMethod("getName").invoke(o); }
        catch (Exception ignore) { return null; }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Return user roles as authorities. Replace with your actual roles logic if needed.
        return Collections.emptyList();
    }

    @Override
    public String getUsername() {
        return this.email; // or use a username field if present
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(this.isActive);
    }
}
