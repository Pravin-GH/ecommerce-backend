package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class UserResDto {
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private List<RoleResDto> roles;

}
