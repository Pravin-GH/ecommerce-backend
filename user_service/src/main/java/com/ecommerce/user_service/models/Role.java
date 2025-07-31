package com.ecommerce.user_service.models;

import com.ecommerce.user_service.dtos.RoleReqDto;
import com.ecommerce.user_service.dtos.RoleResDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity(name = "roles")
public class Role extends BaseModel {
    @Column(unique = true, nullable = false)
    private String roleName;
    private String roleDescription;
//    private String roleType;
    private Boolean isActive = true;

//    For future: to add user status per role type
//    @OneToMany(mappedBy = "roles", fetch = FetchType.EAGER, targetEntity = UserType.class, cascade = CascadeType.PERSIST)
//    private List<UserType> userStatus;

    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<User> users;// = new ArrayList<>();

    public String validateCreateRole() {
        StringBuilder errors = new StringBuilder();
        if(this.id == null || this.id < 0) {
            errors.append("Role id cannot be null or negative, must be default (0).<br>");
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
        role.id = roleReqDto.getRoleId();
        role.roleName = roleReqDto.getRoleName();
        role.roleDescription = roleReqDto.getRoleDescription();
        role.isActive = roleReqDto.isActive();
        return role;
    }

    public RoleResDto toDto() {
        RoleResDto roleResDto = new RoleResDto();
        roleResDto.setRoleId(this.id);
        roleResDto.setRoleName(this.roleName);
        roleResDto.setRoleDescription(this.roleDescription);
        roleResDto.setActive(this.isActive);
        return roleResDto;
    }

    public boolean isIdPresent() {
        return super.getId() > 0;
    }

    public boolean isNamePresent() {
        return this.roleName != null && !this.roleName.isEmpty();
    }
}