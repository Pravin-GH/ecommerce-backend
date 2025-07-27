package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginResDto {
    private String accessToken;
    private Long validBy;
//    private String tokenType;
//    private String refreshToken;
}
