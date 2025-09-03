package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SignInReqDto {
    private String email;
    private String password;
//    private RoleReqDto role;
}
