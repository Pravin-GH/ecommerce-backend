package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin")//({"/admin/**","/admin"})
public class AdminController {

    public AdminController() {

    }

    @PostMapping
    public List<User> getAllUsers() {

    }

    @PostMapping
    public List<Role> getAllRoles() {

    }

    @PostMapping
    public List<User> updateUsersInBulk() {

    }

    @PostMapping
    public List<Role> updateRolesInBulk() {

    }

    @PostMapping
    public List<User> deleteUsersInBulk() {

    }

    @PostMapping
    public List<Role> deleteRolesInBulk() {

    }

    @PostMapping
    public List<User> softDeleteUsersInBulk() {

    }

    @PostMapping
    public List<Role> softDeleteRolesInBulk() {

    }

    @PostMapping
    public List<User> activateUsersInBulk() {

    }

    @PostMapping
    public List<Role> activateRolesInBulk() {

    }

    @PostMapping
    public List<User> deactivateUsersInBulk() {

    }

    @PostMapping
    public List<Role> deactivateRolesInBulk() {

    }

    @PostMapping
    public List<User> addUsersInBulk() {

    }

    @PostMapping
    public List<Role> addRolesInBulk() {

    }

    @PostMapping
    public List<User> replaceUsersInBulk() {

    }

    @PostMapping
    public List<Role> replaceRolesInBulk() {

    }

    @PostMapping
    public List<User> updateUsersInBulk() {

    }

    @PostMapping
    public List<Role> updateRolesInBulk() {

    }




}
