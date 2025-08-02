package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
public class UserWithRolesDto {
    private Long id;
    private String title;
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private Boolean isActive;
    private List<RoleDto> roles; // Simplified role DTO

    @Getter
    @Setter
    public static class RoleDto {
        private Long id;
        private String roleName;
        private String roleDescription;
        private Boolean isActive;

        public static RoleDto fromEntity(Role role) {
            RoleDto dto = new RoleDto();
            dto.setId(role.getId());
            dto.setRoleName(role.getRoleName());
            dto.setRoleDescription(role.getRoleDescription());
            dto.setIsActive(role.getIsActive());
            return dto;
        }
    }

    public static UserWithRolesDto fromEntity(User user) {
        UserWithRolesDto dto = new UserWithRolesDto();
        dto.setId(user.getId());
        dto.setTitle(user.getTitle() == null ? "" : user.getTitle());
        dto.setFirstName(user.getFirstName() == null ? "" : user.getFirstName());
        dto.setLastName(user.getLastName() == null ? "" : user.getLastName());
        dto.setPhone(user.getPhone() == null ? "" : user.getPhone());
        dto.setEmail(user.getEmail() == null ? "" : user.getEmail());
        dto.setIsActive(user.getIsActive());
        
        if (user.getRoles() != null) {
            dto.setRoles(user.getRoles().stream()
                    .map(RoleDto::fromEntity)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
}
