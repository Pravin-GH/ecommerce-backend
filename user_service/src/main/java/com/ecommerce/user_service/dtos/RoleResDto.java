package com.ecommerce.user_service.dtos;

import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.util.List;
import java.util.stream.Collectors;

@Setter
@Getter
public class RoleResDto {
    private Long id;
    private String roleName;
    private String roleDescription;
    private Boolean isActive;
    private List<UserBasicDto> users;
    
    public static RoleResDto fromEntity(Role role, boolean includeUsers) {
        RoleResDto dto = new RoleResDto();
        dto.setId(role.getId());
        dto.setRoleName(role.getRoleName() == null ? "" : role.getRoleName());
        dto.setRoleDescription(role.getRoleDescription() == null ? "" : role.getRoleDescription());
        dto.setIsActive(role.getIsActive());

        // Always set users, even if empty, to avoid null in JSON
        if (role.getUsers() != null && !role.getUsers().isEmpty()) {
            // Initialize Hibernate proxy if it's a proxy
            Hibernate.initialize(role.getUsers());
            dto.setUsers(role.getUsers().stream()
                    .map(UserBasicDto::fromEntity)
                    .collect(Collectors.toList()));
        } else {
            dto.setUsers(new java.util.ArrayList<>());
        }
        
        return dto;
    }
    
    // For backward compatibility
    public static RoleResDto fromEntity(Role role) {
        return fromEntity(role, false);
    }
}
