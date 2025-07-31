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

    @GetMapping({"/users", "/users/"})
    public List<User> getAllUsers() {
        return adminService.getAllUsers();
    }

    @GetMapping({"/users/active", "/users/active/"})
    public List<User> getActiveUsers() {
        return adminService.getAllActiveUsers();
    }

    @GetMapping({"/users/inactive", "/users/inactive/"})
    public List<User> getInactiveUsers() {
        return adminService.getAllInactiveUsers();
    }

    @GetMapping({"/users/{roleName}", "/roles/{roleName}/"})
    public List<User> getUsersByRole(@PathVariable String roleName) {
        return adminService.getAllUsersByRole(roleName);
    }

    @GetMapping({"/users/active/{roleName}", "/users/active/{roleName}/"})
    public List<User> getActiveUsersByRole(@PathVariable String roleName) {
        return adminService.getAllActiveUsersByRole(roleName);
    }

    @GetMapping({"/users/inactive/{roleName}", "/users/inactive/{roleName}/"})
    public List<User> getInactiveUsersByRole(@PathVariable String roleName) {
        return adminService.getAllInactiveUsersByRole(roleName);
    }

    @GetMapping({"/roles", "/roles/"})
    public List<Role> getAllRoles() {
        return adminService.getAllRoles();
    }

    @GetMapping({"/roles/active", "/roles/active/"})
    public List<Role> getActiveRoles() {
        return adminService.getAllActiveRoles();
    }

    @GetMapping({"/roles/inactive", "/roles/inactive/"})
    public List<Role> getInactiveRoles() {
        return adminService.getAllInactiveRoles();
    }

    @GetMapping({"/roles/{userId}", "/roles/{userId}/"})
    public List<Role> getRolesByUserId(@PathVariable Long userId) {
        return adminService.getAllRolesByUser(userId);
    }

    @GetMapping({"/roles/{email}", "/roles/{email}/"})
    public List<Role> getRolesByUserEmail(@PathVariable String email) {
        return adminService.getAllRolesByUser(email);
    }

    @PatchMapping({"/users/activate", "/users/activate/"})
    public List<User> activateUsers(@RequestBody Map<Long, User> userRolesMap) throws UserNotFoundException,
            InvalidUserDetailsException {
        return adminService.activateUsers(userRolesMap);
    }

    @PatchMapping({"/users/deactivate", "/users/deactivate/"})
    public List<User> deactivateUsers(@RequestBody Map<Long, User> userRolesMap) throws UserNotFoundException,
            InvalidUserDetailsException {
        return adminService.deactivateUsers(userRolesMap);
    }

    @PatchMapping({"/users", "/users/"})
    public List<User> updateUsers(@RequestBody Map<Long, User> usersRolesMap) throws UserNotFoundException,
            InvalidUserDetailsException, InvalidRoleDetailsException {
        return adminService.updateUsers(usersRolesMap);
    }

    @PutMapping({"/users", "/users/"})
    public List<User> replaceUsers(@RequestBody Map<Long, User> usersRolesMap) throws UserNotFoundException,
            InvalidUserDetailsException, InvalidRoleDetailsException {
        return adminService.replaceUsers(usersRolesMap);
    }

}
