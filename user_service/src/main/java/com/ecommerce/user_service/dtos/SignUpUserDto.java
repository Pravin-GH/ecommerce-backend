package com.ecommerce.user_service.dtos;


import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SignUpUserDto {
    private Long userId;
    private String title;
    private String firstName;
    private String lastName;
    private String Phone;
    private String email;
    private String password;
    private String roleName;

    private String Address;
    private String City;
    private String State;
    private String ZipCode;
    private String profession;

}
