package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RoleResDto {
    private Long roleId;
    private String roleName;
    private String roleDescription;
    private boolean isActive;
}
