package com.ecommerce.user_service.services;

import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.repositories.RoleRepository;
import com.ecommerce.user_service.repositories.UserRepository;

import java.util.List;

public class AdminServiceImpl implements AdminService {
    UserRepository userRepository;
    RoleRepository roleRepository;

    public AdminServiceImpl(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public List<User> activateUsers(List<User> users) {
        return List.of();
    }

    @Override
    public List<User> deactivateUsers(List<User> users) {
        return List.of();
    }

    @Override
    public List<User> addUsers(List<User> users) {
        return List.of();
    }

    @Override
    public List<User> updateUsers(List<User> users) {
        return List.of();
    }

    @Override
    public List<User> replaceUsers(List<User> users) {
        return List.of();
    }

    @Override
    public User addUser(User user) {
        return null;
    }

    @Override
    public User updateUser(User user) {
        return null;
    }

    @Override
    public User replaceUser(User user) {
        return null;
    }

    @Override
    public User activateUser(User user) {
        return null;
    }

    @Override
    public User deactivateUser(User user) {
        return null;
    }

    @Override
    public List<User> addRolesToUsers(List<User> users) {
        return List.of();
    }

    @Override
    public List<User> updateRolesToUsers(List<User> users) {
        return List.of();
    }

    @Override
    public List<User> replaceRolesToUsers(List<User> users) {
        return List.of();
    }

    @Override
    public List<Role> addRoles(List<Role> roles) {
        return List.of();
    }

    @Override
    public List<Role> updateRoles(List<Role> roles) {
        return List.of();
    }

    @Override
    public List<Role> replaceRoles(List<Role> roles) {
        return List.of();
    }

    @Override
    public List<Role> activateRoles(List<Role> roles) {
        return List.of();
    }

    @Override
    public List<Role> deactivateRoles(List<Role> roles) {
        return List.of();
    }

    @Override
    public Role addRole(Role role) {
        return null;
    }

    @Override
    public Role updateRole(Role role) {
        return null;
    }

    @Override
    public Role replaceRole(Role role) {
        return null;
    }

    @Override
    public Role activateRole(Role role) {
        return null;
    }

    @Override
    public Role deactivateRole(Role role) {
        return null;
    }
}
