package com.ecommerce.user_service.dtos;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class UserResDto {
    private Long id;
    private String title;
    private String firstName;
    private String lastName;
    private String Phone;

    private String email;
    private String password;
    private List<RoleResDto> roles;

    private String Address;
    private String City;
    private String State;
    private String ZipCode;
    private String profession;

}
