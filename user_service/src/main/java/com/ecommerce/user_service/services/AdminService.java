package com.ecommerce.user_service.services;

import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;

import java.util.List;

public interface AdminService {
    List<User> activateUsers(List<User> users);
    List<User> deactivateUsers(List<User> users);

    List<User> addUsers(List<User> users);
    List<User> updateUsers(List<User> users);
    List<User> replaceUsers(List<User> users);

    User addUser(User user);
    User updateUser(User user);
    User replaceUser(User user);
    User activateUser(User user);
    User deactivateUser(User user);

    List<User> addRolesToUsers(List<User> users);
    List<User> updateRolesToUsers(List<User> users);
    List<User> replaceRolesToUsers(List<User> users);


    List<Role> addRoles(List<Role> roles);
    List<Role> updateRoles(List<Role> roles);
    List<Role> replaceRoles(List<Role> roles);
    List<Role> activateRoles(List<Role> roles);
    List<Role> deactivateRoles(List<Role> roles);

    Role addRole(Role role);
    Role updateRole(Role role);
    Role replaceRole(Role role);
    Role activateRole(Role role);
    Role deactivateRole(Role role);
}
