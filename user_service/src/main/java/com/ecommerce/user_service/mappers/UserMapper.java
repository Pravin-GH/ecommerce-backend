package com.ecommerce.user_service.mappers;

import com.ecommerce.user_service.dtos.*;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserAddress;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class UserMapper {
    private UserMapper() {}

    public static UserResDto toDto(User user) {
        if (user == null) return null;
        UserResDto userDto = new UserResDto();
        userDto.setId(user.getId());
        userDto.setTitle(nz(user.getTitle()));
        userDto.setFirstName(nz(user.getFirstName()));
        userDto.setLastName(nz(user.getLastName()));
        userDto.setPhone(nz(user.getPhone()));
        userDto.setEmail(nz(user.getEmail()));
        userDto.setPassword(nz(user.getPassword()));
        userDto.setProfession(nz(user.getProfession()));

        if (user.getRoles() != null) {
            List<RoleResDto> roleDtos = new ArrayList<>();
            for (Role role : user.getRoles()) {
                roleDtos.add(role.toDto());
            }
            userDto.setRoles(roleDtos);
        } else {
            userDto.setRoles(Collections.emptyList());
        }

        UserAddress userAddress = user.getAddress();
        userDto.setAddress(userAddress != null ? AddressMapper.toDto(userAddress) : null);
        return userDto;
    }

    public static User toEntity(UserResDto userDto) {
        if (userDto == null) return null;
        User user = new User();
        user.setId(userDto.getId());
        user.setTitle(userDto.getTitle());
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setPhone(userDto.getPhone());
        user.setEmail(userDto.getEmail());
        user.setPassword(userDto.getPassword());
        user.setProfession(userDto.getProfession());

        if (userDto.getRoles() != null) {
            List<Role> roles = new ArrayList<>();
            for (RoleResDto r : userDto.getRoles()) {
                if (r == null) continue;
                Role role = new Role();
                role.setId(r.getId());
                role.setRoleName(r.getRoleName());
                role.setRoleDescription(r.getRoleDescription());
                role.setIsActive(r.getIsActive());
                roles.add(role);
            }
            user.setRoles(roles);
        }

        if (userDto.getAddress() != null) {
            UserAddress userAddress = AddressMapper.toEntity(userDto.getAddress());
            userAddress.setUser(user);
            user.setAddress(userAddress);
        }
        return user;
    }

    public static User toEntity(UserReqDto userDto) {
        if (userDto == null) return null;
        User user = new User();
        user.setId(userDto.getId());
        user.setTitle(userDto.getTitle());
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setPhone(userDto.getPhone());
        user.setEmail(userDto.getEmail());
        user.setPassword(userDto.getPassword());
        user.setProfession(userDto.getProfession());

        Role role = new Role();
        role.setId(userDto.getRole().getId());
        role.setRoleName(userDto.getRole().getRoleName());
        role.setRoleDescription(userDto.getRole().getRoleDescription());
        role.setIsActive(userDto.getRole().getIsActive());
        user.setRoles(List.of(role));

        if (userDto.getAddress() != null) {
            UserAddress userAddress = AddressMapper.toEntity(userDto.getAddress());
            userAddress.setUser(user);
            user.setAddress(userAddress);
        }
        return user;
    }


    public static User fromSignUpDto(SignUpUserDto dto) {
        if (dto == null) return null;

        User user = new User();
        user.setTitle(dto.getTitle());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setProfession(dto.getProfession());

        CreateAddressDto addrDto = dto.getCreateAddress();
        if (addrDto != null) {
            UserAddress address = AddressMapper.toEntity(addrDto);
            if (address != null) {
                address.setUser(user);
                user.setAddress(address);
            }
        }
        return user;
    }

    //null to zero length: to ensure no nulls in objects/json
    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
