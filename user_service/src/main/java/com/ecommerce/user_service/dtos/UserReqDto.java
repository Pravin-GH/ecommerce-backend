package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserReqDto {
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private RoleReqDto role;
//    private List<RoleReqDto> roles;
}
