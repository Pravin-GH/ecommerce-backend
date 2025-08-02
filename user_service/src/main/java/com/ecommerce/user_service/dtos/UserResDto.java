package com.ecommerce.user_service.dtos;

import com.ecommerce.user_service.models.User;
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

    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String profession;

    public static UserResDto fromEntity(User user) {
        UserResDto dto = new UserResDto();
        dto.setId(user.getId());
        dto.setTitle(user.getTitle() == null ? "" : user.getTitle());
        dto.setFirstName(user.getFirstName() == null ? "" : user.getFirstName());
        dto.setLastName(user.getLastName() == null ? "" : user.getLastName());
        dto.setPhone(user.getPhone() == null ? "" : user.getPhone());
        dto.setEmail(user.getEmail() == null ? "" : user.getEmail());
        dto.setPassword(user.getPassword() == null ? "" : user.getPassword());
        dto.setAddress(user.getAddress() == null ? "" : user.getAddress());
        dto.setCity(user.getCity() == null ? "" : user.getCity());
        dto.setState(user.getState() == null ? "" : user.getState());
        dto.setZipCode(user.getZipCode() == null ? "" : user.getZipCode());
        dto.setProfession(user.getProfession() == null ? "" : user.getProfession());

        // Convert user.getRoles() (List<Role>) to List<RoleResDto>
        if (user.getRoles() != null) {
            dto.setRoles(user.getRoles().stream()
                .map(RoleResDto::fromEntity)
                .collect(java.util.stream.Collectors.toList()));
        } else {
            dto.setRoles(new java.util.ArrayList<>());
        }

        return dto;
    }
}
