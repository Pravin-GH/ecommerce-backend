package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SessionDto {
    private String email;
    private String accessToken;
    private Long validBy;
    private Long id;
    private String firstName;
    private String lastName;
    private String role;
    private String phone;

//    private String tokenType;
//    private String refreshToken;
}
