package com.ecommerce.user_service.models;

import com.ecommerce.user_service.dtos.RoleReqDto;
import com.ecommerce.user_service.dtos.RoleResDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "roles")
public class Role extends BaseModel {
    @Column(unique = true, nullable = false)
    private String roleName;
    private String roleDescription;
//    private String roleType;
    private Boolean isActive = true;

//    For future: to add user itemStatus per role type
//    @OneToMany(mappedBy = "roles", fetch = FetchType.EAGER, targetEntity = UserType.class, cascade = CascadeType.PERSIST)
//    private List<UserType> userStatus;


    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"roles", "password"}) // Prevent infinite recursion and hide sensitive data
    private List<User> users = new ArrayList<>();


    public String validateCreateRole() {
        StringBuilder errors = new StringBuilder();
        if(this.id != null && this.id != 0) { //this.id < 0) {
            errors.append("For new Role, Id should be default (0). If trying to update or replace existing category use the appropriate actions<br>");
        }

        if (this.roleName == null || this.roleName.isEmpty()){
            errors.append("Role name cannot be empty.<br>");
        }
        return errors.toString();
    }

    public String validateUpdateReplaceRole() {
        StringBuilder errors = new StringBuilder();
        if(this.id == null || this.id < 0) {
            errors.append("Role id cannot be null, default (0) or negative.<br>");
        }

        if (this.roleName == null || this.roleName.isEmpty()){
            errors.append("Role name cannot be empty.<br>");
        }

        return errors.toString();
    }

    public static Role fromDto(RoleReqDto roleReqDto) {
        Role role = new Role();
        role.id = roleReqDto.getId();
        role.roleName = roleReqDto.getRoleName();
        role.roleDescription = roleReqDto.getRoleDescription();
        role.isActive = roleReqDto.getIsActive();

        return role;
    }

    public RoleResDto toDto() {
        RoleResDto roleResDto = new RoleResDto();
        roleResDto.setId(this.id);
        roleResDto.setRoleName(this.roleName);
        roleResDto.setRoleDescription(this.roleDescription);
        roleResDto.setIsActive(this.isActive);
//        roleResDto.setUsers(null);
        return roleResDto;
    }

    public boolean isIdPresent() {
        return super.getId() > 0;
    }

    public boolean isNamePresent() {
        return this.roleName != null && !this.roleName.isEmpty();
    }
}