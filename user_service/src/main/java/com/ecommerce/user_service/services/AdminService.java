package com.ecommerce.user_service.services;

import com.ecommerce.user_service.dtos.UserResponseDto;
import com.ecommerce.user_service.exceptions.InvalidRoleDetailsException;
import com.ecommerce.user_service.exceptions.InvalidUserDetailsException;
import com.ecommerce.user_service.exceptions.UserAlreadyExistsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;

import java.util.List;
import java.util.Map;

public interface AdminService {

    List<User> getAllUsers();
    List<User> getAllActiveUsers();
    List<User> getAllInactiveUsers();
    List<User> getAllUsersByRole(String roleName);
    List<User> getAllActiveUsersByRole(String roleName);
    List<User> getAllInactiveUsersByRole(String roleName);
    List<User> getAllUsersWithRoles();
    User getUserById(Long id) throws UserNotFoundException;

    List<Role> getAllRoles();
    List<Role> getAllRolesWithUsers();
    List<Role> getAllActiveRoles();
    List<Role> getAllInactiveRoles();
    List<Role> getAllRolesByUserId(Long userId);
    List<Role> getAllRolesByUserEmail(String email);
    Role getRoleByRoleId(Long roleId) throws InvalidRoleDetailsException;
    Role getRoleByRoleIdWithUsers(Long roleId) throws InvalidRoleDetailsException;

    List<User> activateUsers(Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException;
    List<User> deactivateUsers(Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException;

//Users Bulk Operations
    List<User> addUsers(List<User> users) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException;
    List<User> updateUsers(Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException;
    List<User> replaceUsers(Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException;

//Users Operations
    User addUser(User user) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException;
    User updateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException;
    User replaceUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException;
    User activateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException;
    User deactivateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException;

//Users and Roles Bulk Operations
    List<User> assignRoles(Map<User, List<Role>> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException;
    List<User> updateRolesToUsers(Map<User, List<Role>> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException;
    List<User> replaceRolesToUsers(Map<User, List<Role>> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException;

//Users and Roles Operations
    User assignRoles(User user, List<Role> roles) throws UserNotFoundException;
    User updateRoles(User user, List<Role> roles) throws UserNotFoundException;
    User replaceRoles(User user, List<Role> roles) throws UserNotFoundException;

//Roles Bulk Operations
    List<Role> addRoles(List<Role> roles) throws InvalidRoleDetailsException;
    List<Role> updateRoles(List<Role> roles) throws InvalidRoleDetailsException;
    List<Role> replaceRoles(List<Role> roles) throws InvalidRoleDetailsException;
    List<Role> activateRoles(List<Role> roles) throws InvalidRoleDetailsException;
    List<Role> deactivateRoles(List<Role> roles) throws InvalidRoleDetailsException;

//Roles Operations
    Role addRole(Role role) throws InvalidRoleDetailsException;
    Role updateRole(Role role) throws InvalidRoleDetailsException;
    Role replaceRole(Role role) throws InvalidRoleDetailsException;
    Role activateRole(Role role) throws InvalidRoleDetailsException;
    Role deactivateRole(Role role) throws InvalidRoleDetailsException;

}
