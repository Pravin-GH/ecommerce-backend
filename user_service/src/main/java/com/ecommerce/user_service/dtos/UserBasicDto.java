package com.ecommerce.user_service.dtos;

import com.ecommerce.user_service.models.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserBasicDto {
    private Long id;
    private String title;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Boolean isActive;

    public static UserBasicDto fromEntity(User user) {
        UserBasicDto dto = new UserBasicDto();
        dto.setId(user.getId());
        dto.setTitle(user.getTitle());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setIsActive(user.getIsActive());
        return dto;
    }
}
