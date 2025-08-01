package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.dtos.RoleResDto;
import com.ecommerce.user_service.dtos.UserResDto;
import com.ecommerce.user_service.exceptions.InvalidRoleDetailsException;
import com.ecommerce.user_service.exceptions.InvalidUserDetailsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.services.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")//({"/admin/**","/admin"})
public class AdminController {

    AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping({"/users", "/users/"})
    public List<UserResDto> getAllUsers() {
        List<User> users = adminService.getAllUsers();
        return toUserResDtoList(users);
    }

    @GetMapping({"/users/active", "/users/active/"})
    public List<UserResDto> getActiveUsers() {
        List<User> users = adminService.getAllActiveUsers();

        return toUserResDtoList(users);
    }

    @GetMapping({"/users/inactive", "/users/inactive/"})
    public List<UserResDto> getInactiveUsers() {
        List<User> users = adminService.getAllInactiveUsers();
        return toUserResDtoList(users);
    }

    @GetMapping({"/users/{roleName}", "/roles/{roleName}/"})
    public List<UserResDto> getUsersByRole(@PathVariable String roleName) {
        List<User> users = adminService.getAllUsersByRole(roleName);
        return toUserResDtoList(users);
    }

    @GetMapping({"/users/active/{roleName}", "/users/active/{roleName}/"})
    public List<UserResDto> getActiveUsersByRole(@PathVariable String roleName) {
        List<User> users = adminService.getAllActiveUsersByRole(roleName);

        return toUserResDtoList(users);
    }

    @GetMapping({"/users/inactive/{roleName}", "/users/inactive/{roleName}/"})
    public List<UserResDto> getInactiveUsersByRole(@PathVariable String roleName) {
        List<User> users = adminService.getAllInactiveUsersByRole(roleName);
        return toUserResDtoList(users);
    }

    private List<UserResDto> toUserResDtoList(List<User> users) {
        return toUserResDtoList(users);
    }

    @GetMapping({"/roles", "/roles/"})
    public List<RoleResDto> getAllRoles() {
        List<Role> roles = adminService.getAllRoles();

        return toRoleResDtoList(roles);
    }

    private List<RoleResDto> toRoleResDtoList(List<Role> roles) {
        return roles.stream().map(Role::toDto).toList();
    }

    @GetMapping({"/roles/active", "/roles/active/"})
    public List<RoleResDto> getActiveRoles() {
        List<Role> roles = adminService.getAllActiveRoles();
        return toRoleResDtoList(roles);
    }

    @GetMapping({"/roles/inactive", "/roles/inactive/"})
    public List<RoleResDto> getInactiveRoles() {
        List<Role> roles = adminService.getAllInactiveRoles();
        return toRoleResDtoList(roles);
    }

    @GetMapping({"/roles/{roleId}", "/roles/{roleId}/"})
    public RoleResDto getRolesByRoleId(@PathVariable Long roleId) throws InvalidRoleDetailsException {
        return adminService.getRoleByRoleId(roleId).toDto();
    }

    @GetMapping({"/roles/userid/{userId}", "/roles/userid/{userId}/"})
    public List<RoleResDto> getRolesByUserId(@PathVariable Long userId) {
        List<Role> roles = adminService.getAllRolesByUserId(userId);
        return toRoleResDtoList(roles);
    }

    @GetMapping({"/roles/email/{email}", "/roles/email/{email}/"})
    public List<RoleResDto> getRolesByUserEmail(@PathVariable String email) {
        List<Role> roles = adminService.getAllRolesByUserEmail(email);
        return toRoleResDtoList(roles);
    }

    @PatchMapping({"/users/activate", "/users/activate/"})
    public List<UserResDto> activateUsers(@RequestBody Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException {
        List<User> activatedUsers = adminService.activateUsers(userRolesMap);
        return toUserResDtoList(activatedUsers);
    }

    @PatchMapping({"/users/deactivate", "/users/deactivate/"})
    public List<UserResDto> deactivateUsers(@RequestBody Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException {
        List<User> deactivatedUsers = adminService.deactivateUsers(userRolesMap);
        return toUserResDtoList(deactivatedUsers);
    }

    @PatchMapping({"/users", "/users/"})
    public List<UserResDto> updateUsers(@RequestBody Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        List<User> updatedUsers = adminService.updateUsers(usersRolesMap);
        return toUserResDtoList(updatedUsers);
    }

    @PutMapping({"/users", "/users/"})
    public List<UserResDto> replaceUsers(@RequestBody Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        List<User> replacedUsers = adminService.replaceUsers(usersRolesMap);
        return toUserResDtoList(replacedUsers);
    }

}
