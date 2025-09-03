package com.ecommerce.user_service.dtos;

import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.mappers.UserMapper;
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
    private String phone;

    private String email;
    private String password;
    private List<RoleResDto> roles;

    // Changed: single address
    private AddressDto address;

    private String profession;

    // Delegates to mapper (best practice: keep DTOs thin)
    public static UserResDto fromEntity(User user) {
        return UserMapper.toDto(user);
    }

/*
    public static User toEntity(UserReqDto dto) {
        return UserMapper.toEntity(dto);
    }
*/
}
