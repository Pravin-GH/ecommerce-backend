package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.dtos.RoleResDto;
import com.ecommerce.user_service.dtos.UserResponseDto;
import com.ecommerce.user_service.dtos.UserResDto;
import com.ecommerce.user_service.exceptions.InvalidRoleDetailsException;
import com.ecommerce.user_service.exceptions.InvalidUserDetailsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.services.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")//({"/admin/**","/admin"})
public class AdminController {

    AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) throws UserNotFoundException {
        User user = adminService.getUserById(id);
        return ResponseEntity.ok(UserResponseDto.fromEntity(user));
    }

    @GetMapping({"/users", "/users/"})
    public List<UserResponseDto> getAllUsers(@RequestParam(required = false, defaultValue = "false") boolean includeRoles) {
        List<User> users = includeRoles ? adminService.getAllUsersWithRoles() : adminService.getAllUsers();
        return users.stream().map(UserResponseDto::fromEntity).toList();
    }

    @GetMapping({"/users/active", "/users/active/"})
    public ResponseEntity<List<UserResponseDto>> getActiveUsers() {
        List<User> users = adminService.getAllActiveUsers();
        List<UserResponseDto> userDtos = users.stream()
                .map(UserResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    @GetMapping({"/users/inactive", "/users/inactive/"})
    public ResponseEntity<List<UserResponseDto>> getInactiveUsers() {
        List<User> users = adminService.getAllInactiveUsers();
        List<UserResponseDto> userDtos = users.stream()
                .map(UserResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    @GetMapping({"/users/role/{roleName}", "/users/role/{roleName}/"})
    public ResponseEntity<List<UserResponseDto>> getUsersByRole(@PathVariable String roleName) {
        List<User> users = adminService.getAllUsersByRole(roleName);
        List<UserResponseDto> userDtos = users.stream()
                .map(UserResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    @GetMapping({"/users/active/role/{roleName}", "/users/active/role/{roleName}/"})
    public ResponseEntity<List<UserResponseDto>> getActiveUsersByRole(@PathVariable String roleName) {
        List<User> users = adminService.getAllActiveUsersByRole(roleName);
        List<UserResponseDto> userDtos = users.stream()
                .map(UserResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    @GetMapping({"/users/inactive/role/{roleName}", "/users/inactive/role/{roleName}/"})
    public ResponseEntity<List<UserResponseDto>> getInactiveUsersByRole(@PathVariable String roleName) {
        List<User> users = adminService.getAllInactiveUsersByRole(roleName);
        List<UserResponseDto> userDtos = users.stream()
                .map(UserResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    @GetMapping({"/roles", "/roles/"})
    public List<RoleResDto> getAllRoles(@RequestParam(required = false, defaultValue = "false") boolean includeUsers) {
        List<Role> roles = includeUsers ? adminService.getAllRolesWithUsers() : adminService.getAllRoles();
        return roles.stream().map(role -> RoleResDto.fromEntity(role, includeUsers)).toList();
    }

    private List<RoleResDto> toRoleResDtoList(List<Role> roles, boolean includeUsers) {
        return roles.stream()
                .map(role -> RoleResDto.fromEntity(role, includeUsers))
                .toList();
    }

    @GetMapping({"/roles/active", "/roles/active/"})
    public ResponseEntity<List<RoleResDto>> getActiveRoles(
            @RequestParam(required = false, defaultValue = "false") boolean includeUsers) {
        try {
            List<Role> roles = includeUsers ? 
                adminService.getAllActiveRoles().stream()
                    .map(role -> {
                        try {
                            return adminService.getRoleByRoleIdWithUsers(role.getId());
                        } catch (InvalidRoleDetailsException e) {
                            throw new RuntimeException("Error fetching role with users: " + e.getMessage(), e);
                        }
                    })
                    .toList() :
                adminService.getAllActiveRoles();
            List<RoleResDto> roleDtos = roles.stream()
                    .map(role -> RoleResDto.fromEntity(role, includeUsers))
                    .toList();
            return ResponseEntity.ok(roleDtos);
        } catch (Exception e) {
            throw new RuntimeException("Error processing active roles: " + e.getMessage(), e);
        }
    }

    @GetMapping({"/roles/inactive", "/roles/inactive/"})
    public ResponseEntity<List<RoleResDto>> getInactiveRoles(
            @RequestParam(required = false, defaultValue = "false") boolean includeUsers) {
        try {
            List<Role> roles = includeUsers ? 
                adminService.getAllInactiveRoles().stream()
                    .map(role -> {
                        try {
                            return adminService.getRoleByRoleIdWithUsers(role.getId());
                        } catch (InvalidRoleDetailsException e) {
                            throw new RuntimeException("Error fetching role with users: " + e.getMessage(), e);
                        }
                    })
                    .toList() :
                adminService.getAllInactiveRoles();
            List<RoleResDto> roleDtos = roles.stream()
                    .map(role -> RoleResDto.fromEntity(role, includeUsers))
                    .toList();
            return ResponseEntity.ok(roleDtos);
        } catch (Exception e) {
            throw new RuntimeException("Error processing inactive roles: " + e.getMessage(), e);
        }
    }

    @GetMapping({"/roles/{roleId}", "/roles/{roleId}/"})
    public ResponseEntity<RoleResDto> getRoleById(@PathVariable Long roleId, @RequestParam(required = false, defaultValue = "true") boolean includeUsers) throws InvalidRoleDetailsException {
        Role role = adminService.getRoleByRoleIdWithUsers(roleId);
        // Always include users for this endpoint (per user request)
        return ResponseEntity.ok(RoleResDto.fromEntity(role, true));
    }

    @GetMapping({"/roles/user/{userId}", "/roles/user/{userId}/"})
    public ResponseEntity<List<RoleResDto>> getRolesByUserId(
            @PathVariable Long userId,
            @RequestParam(required = false, defaultValue = "false") boolean includeUsers) {
        try {
            List<Role> roles = includeUsers ?
                adminService.getAllRolesByUserId(userId).stream()
                    .map(role -> {
                        try {
                            return adminService.getRoleByRoleIdWithUsers(role.getId());
                        } catch (InvalidRoleDetailsException e) {
                            throw new RuntimeException("Error fetching role with users: " + e.getMessage(), e);
                        }
                    })
                    .toList() :
                adminService.getAllRolesByUserId(userId);
            List<RoleResDto> roleDtos = roles.stream()
                    .map(role -> RoleResDto.fromEntity(role, includeUsers))
                    .toList();
            return ResponseEntity.ok(roleDtos);
        } catch (Exception e) {
            throw new RuntimeException("Error processing roles by user ID: " + e.getMessage(), e);
        }
    }

    @GetMapping({"/roles/email/{email}", "/roles/email/{email}/"})
    public ResponseEntity<List<RoleResDto>> getRolesByUserEmail(
            @PathVariable String email,
            @RequestParam(required = false, defaultValue = "false") boolean includeUsers) {
        try {
            List<Role> roles = includeUsers ?
                adminService.getAllRolesByUserEmail(email).stream()
                    .map(role -> {
                        try {
                            return adminService.getRoleByRoleIdWithUsers(role.getId());
                        } catch (InvalidRoleDetailsException e) {
                            throw new RuntimeException("Error fetching role with users: " + e.getMessage(), e);
                        }
                    })
                    .toList() :
                adminService.getAllRolesByUserEmail(email);
            List<RoleResDto> roleDtos = roles.stream()
                    .map(role -> RoleResDto.fromEntity(role, includeUsers))
                    .toList();
            return ResponseEntity.ok(roleDtos);
        } catch (Exception e) {
            throw new RuntimeException("Error processing roles by email: " + e.getMessage(), e);
        }
    }

    @PatchMapping({"/users/activate", "/users/activate/"})
    public ResponseEntity<List<UserResponseDto>> activateUsers(@RequestBody Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException {
        List<User> activatedUsers = adminService.activateUsers(userRolesMap);
        List<UserResponseDto> userDtos = activatedUsers.stream()
                .map(UserResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    @PatchMapping({"/users/deactivate", "/users/deactivate/"})
    public ResponseEntity<List<UserResponseDto>> deactivateUsers(@RequestBody Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException {
        List<User> deactivatedUsers = adminService.deactivateUsers(userRolesMap);
        List<UserResponseDto> userDtos = deactivatedUsers.stream()
                .map(UserResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    @PatchMapping({"/users", "/users/"})
    public ResponseEntity<List<UserResponseDto>> updateUsers(@RequestBody Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        List<User> updatedUsers = adminService.updateUsers(usersRolesMap);
        List<UserResponseDto> userDtos = updatedUsers.stream()
                .map(UserResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    @PutMapping({"/users", "/users/"})
    public ResponseEntity<List<UserResponseDto>> replaceUsers(@RequestBody Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        List<User> replacedUsers = adminService.replaceUsers(usersRolesMap);
        List<UserResponseDto> userDtos = replacedUsers.stream()
                .map(UserResponseDto::fromEntity)
                .toList();
        return ResponseEntity.ok(userDtos);
    }

}
