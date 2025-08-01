package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RoleReqDto {
    private Long id;
    private String roleName;
    private String roleDescription;
    private Boolean isActive;

}
