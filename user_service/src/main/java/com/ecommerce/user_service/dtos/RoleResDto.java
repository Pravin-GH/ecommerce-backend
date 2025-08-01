package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class RoleResDto {
    private Long id;
    private String roleName;
    private String roleDescription;
    private Boolean isActive;

    private List<UserResDto> users;
}
