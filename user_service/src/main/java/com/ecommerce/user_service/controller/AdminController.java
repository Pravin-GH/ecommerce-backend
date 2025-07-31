package com.ecommerce.user_service.controller;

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

    @GetMapping
    public List<User> getAllUsers() {
        return adminService.getAllUsers();
    }

    @GetMapping
    public List<User> getActiveUsers() {
        return adminService.getAllActiveUsers();
    }

    @GetMapping
    public List<User> getInactiveUsers() {
        return adminService.getAllInactiveUsers();
    }

    @GetMapping
    public List<User> getUsersByRole(String roleName) {
        return adminService.getAllUsersByRole(roleName);
    }

    @GetMapping
    public List<User> getActiveUsersByRole(String roleName) {
        return adminService.getAllActiveUsersByRole(roleName);
    }

    @GetMapping
    public List<User> getInactiveUsersByRole(String roleName) {
        return adminService.getAllInactiveUsersByRole(roleName);
    }

    @GetMapping
    public List<Role> getAllRoles() {
        return adminService.getAllRoles();
    }

    @GetMapping
    public List<Role> getActiveRoles() {
        return adminService.getAllActiveRoles();
    }

    @GetMapping
    public List<Role> getInactiveRoles() {
        return adminService.getAllInactiveRoles();
    }

    @GetMapping
    public List<Role> getRolesByUserId(Long userId) {
        return adminService.getAllRolesByUser(userId);
    }

    @GetMapping
    public List<Role> getRolesByUserEmail(String email) {
        return adminService.getAllRolesByUser(email);
    }

    @PatchMapping
    public List<User> activateUsers(Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException {
        return adminService.activateUsers(userRolesMap);
    }

    @PatchMapping
    public List<User> deactivateUsers(Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException {
        return adminService.deactivateUsers(userRolesMap);
    }

    @PatchMapping
    public List<User> updateUsers(Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        return adminService.updateUsers(usersRolesMap);
    }

    @PutMapping
    public List<User> replaceUsers(Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        return adminService.replaceUsers(usersRolesMap);
    }


}
