package com.ecommerce.user_service.services;

import com.ecommerce.user_service.dtos.UserResponseDto;
import com.ecommerce.user_service.exceptions.InvalidRoleDetailsException;
import com.ecommerce.user_service.exceptions.InvalidUserDetailsException;
import com.ecommerce.user_service.exceptions.UserAlreadyExistsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.repositories.RoleRepository;
import com.ecommerce.user_service.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Transactional
@Service
public class AdminServiceImpl implements AdminService {
    UserRepository userRepository;
    RoleRepository roleRepository;

    UserService userService;
    RoleService roleService;

    public AdminServiceImpl(UserRepository userRepository, RoleRepository roleRepository, UserService userService, RoleService roleService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userService = userService;
        this.roleService = roleService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            // Fetch roles for user by column name
            List<jakarta.persistence.Tuple> roleRows = userRepository.findRolesByUserIdNative(user.getId());
            List<Role> roles = new ArrayList<>();
            for (jakarta.persistence.Tuple tuple : roleRows) {
                Role role = new Role();
                role.setId(tuple.get("id", Long.class));
                role.setRoleName(tuple.get("roleName", String.class));
                role.setRoleDescription(tuple.get("roleDescription", String.class));
                role.setIsActive(tuple.get("isActive", Boolean.class));
                roles.add(role);
            }
            user.setRoles(roles);
        }
        return users;
    }

    @Override
    public List<User> getAllActiveUsers() {
        return userRepository.findAllByIsActiveIsTrue();
    }

    @Override
    public List<User> getAllInactiveUsers() {
        return userRepository.findAllByIsActiveIsFalse();
    }

    @Override
    public List<User> getAllUsersByRole(String roleName) {
        return userRepository.findUsersByRoleName(roleName);
    }

    @Override
    public List<User> getAllActiveUsersByRole(String roleName) {
        return userRepository.findUsersByRoleName(roleName).stream()
                .filter(User::getIsActive)
                .toList();
    }

    @Override
    public List<User> getAllInactiveUsersByRole(String roleName) {
        return userRepository.findUsersByRoleName(roleName).stream()
                .filter(user -> !user.getIsActive())
                .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) throws UserNotFoundException {
        User user = userRepository.findByIdWithRolesNative(id);
        if (user == null) throw new UserNotFoundException("User not found for id: " + id);
        // Fetch roles for this user
        List<jakarta.persistence.Tuple> roleRows = userRepository.findRolesByUserIdNative(id);
        List<Role> roles = new ArrayList<>();
        for (jakarta.persistence.Tuple tuple : roleRows) {
            Role role = new Role();
            role.setId(tuple.get("id", Long.class));
            role.setRoleName(tuple.get("roleName", String.class));
            role.setRoleDescription(tuple.get("roleDescription", String.class));
            role.setIsActive(tuple.get("isActive", Boolean.class));
            roles.add(role);
        }
        user.setRoles(roles);
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsersWithRoles() {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            List<jakarta.persistence.Tuple> roleRows = userRepository.findRolesByUserIdNative(user.getId());
            List<Role> roles = new ArrayList<>();
            for (jakarta.persistence.Tuple tuple : roleRows) {
                Role role = new Role();
                role.setId(tuple.get("id", Long.class));
                role.setRoleName(tuple.get("roleName", String.class));
                role.setRoleDescription(tuple.get("roleDescription", String.class));
                role.setIsActive(tuple.get("isActive", Boolean.class));
                roles.add(role);
            }
            user.setRoles(roles);
        }
        return users;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        List<Role> roles = roleRepository.findAll();
        for (Role role : roles) {
            List<jakarta.persistence.Tuple> userRows = roleRepository.findUsersByRoleIdNative(role.getId());
            List<User> users = new ArrayList<>();
            for (jakarta.persistence.Tuple tuple : userRows) {
                User user = new User();
                user.setId(tuple.get("id", Long.class));
                user.setTitle(tuple.get("title", String.class));
                user.setFirstName(tuple.get("firstName", String.class));
                user.setLastName(tuple.get("lastName", String.class));
                user.setEmail(tuple.get("email", String.class));
                user.setPhone(tuple.get("phone", String.class));
                user.setIsActive(tuple.get("isActive", Boolean.class));
                users.add(user);
            }
            role.setUsers(users);
        }
        return roles;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRolesWithUsers() {
        List<Role> roles = roleRepository.findAll();
        for (Role role : roles) {
            List<jakarta.persistence.Tuple> userRows = roleRepository.findUsersByRoleIdNative(role.getId());
            List<User> users = new ArrayList<>();
            for (jakarta.persistence.Tuple tuple : userRows) {
                User user = mapUserFromRow(tuple);
                users.add(user);
            }
            role.setUsers(users);
        }
        return roles;
    }

    // Helper method to map Tuple to User (minimal, non-recursive, only basic fields)
    private User mapUserFromRow(jakarta.persistence.Tuple tuple) {
        User user = new User();
        // MySQL/MariaDB returns columns as: is_active, id, created_at, updated_at, email, first_name, last_name, password
        user.setIsActive(tuple.get("isActive", Boolean.class));
        user.setId(tuple.get("id", Long.class));
        // user.setCreatedAt(tuple.get("createdAt", Long.class)); // if you want to use
        // user.setUpdatedAt(tuple.get("updatedAt", Long.class)); // if you want to use
        user.setEmail(tuple.get("email", String.class));
        user.setFirstName(tuple.get("firstName", String.class));
        user.setLastName(tuple.get("lastName", String.class));
        user.setPassword(tuple.get("password", String.class));
        // Do NOT set roles to avoid circular reference
        return user;
    }

    @Override
    public List<Role> getAllActiveRoles() {
        return roleRepository.findAllByIsActiveIsTrue();
    }

    @Override
    public List<Role> getAllInactiveRoles() {
        return roleRepository.findAllByIsActiveIsFalse();
    }

    @Override
    public List<Role> getAllRolesByUserId(Long userId) {
        return roleRepository.findAllByUsers_Id(userId);
    }

    @Override
    public List<Role> getAllRolesByUserEmail(String email) {
        return roleRepository.findAllByUsers_Email(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Role getRoleByRoleId(Long roleId) throws InvalidRoleDetailsException {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new InvalidRoleDetailsException("Invalid Role ID: " + roleId));
    }
    
    @Transactional(readOnly = true)
    public Role getRoleByRoleIdWithUsers(Long roleId) throws InvalidRoleDetailsException {
        return roleService.getRoleByIdWithUsers(roleId);
    }

    @Override
    public List<User> activateUsers(Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException {
        List<User> activatedUsers = new ArrayList<>();
        for(Map.Entry<Long, User> entry : userRolesMap.entrySet()) {
            activatedUsers.add(userService.reactivateUser(entry.getKey(), entry.getValue()));
        }
        return activatedUsers;
    }

    @Override
    public List<User> deactivateUsers(Map<Long, User> userRolesMap) throws UserNotFoundException, InvalidUserDetailsException {
        List<User> deactivatedUsers = new ArrayList<>();
        for(Map.Entry<Long, User> entry : userRolesMap.entrySet()) {
            deactivatedUsers.add(userService.deactivateUser(entry.getKey(), entry.getValue()));
        }
        return deactivatedUsers;
    }

    @Override
    public List<User> addUsers(List<User> users) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException {
        List<User> createdUsers = new ArrayList<>();
        for (User user : users) {
            createdUsers.add(userService.createUser(user));
        }
        return createdUsers;
    }

    @Override
    public List<User> updateUsers(Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        List<User> updatedUsers = new ArrayList<>();
        for(Map.Entry<Long, User> entry : usersRolesMap.entrySet()) {
            updatedUsers.add(userService.updateUser(entry.getKey(), entry.getValue()));
        }
        return updatedUsers;
    }

    @Override
    public List<User> replaceUsers(Map<Long, User> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        List<User> replacedUsers = new ArrayList<>();
        for(Map.Entry<Long, User> entry : usersRolesMap.entrySet()) {
            replacedUsers.add(userService.replaceUser(entry.getKey(), entry.getValue()));
        }
        return replacedUsers;
    }

    @Override
    public User addUser(User user) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException {
        return userService.createUser(user);
    }

    @Override
    public User updateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        return userService.updateUser(id, user);
    }

    @Override
    public User replaceUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        return userService.replaceUser(id, user);
    }

    @Override
    public User activateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException {
        return userService.reactivateUser(id, user);
    }

    @Override
    public User deactivateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException {
        return userService.deactivateUser(id, user);
    }

    @Override
    public List<User> assignRoles(Map<User, List<Role>> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {

        return List.of();
    }

    @Override
    public List<User> updateRolesToUsers(Map<User, List<Role>> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        return List.of();
    }

    @Override
    public List<User> replaceRolesToUsers(Map<User, List<Role>> usersRolesMap) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        return List.of();
    }

    @Override
    public User assignRoles(User user, List<Role> roles) throws UserNotFoundException {
        return null;
    }

    @Override
    public User updateRoles(User user, List<Role> roles) throws UserNotFoundException {
        return null;
    }

    @Override
    public User replaceRoles(User user, List<Role> roles) throws UserNotFoundException {
        return null;
    }

    @Override
    public List<Role> addRoles(List<Role> roles) throws InvalidRoleDetailsException {
        return List.of();
    }

    @Override
    public List<Role> updateRoles(List<Role> roles) throws InvalidRoleDetailsException {
        return List.of();
    }

    @Override
    public List<Role> replaceRoles(List<Role> roles) throws InvalidRoleDetailsException {
        return List.of();
    }

    @Override
    public List<Role> activateRoles(List<Role> roles) throws InvalidRoleDetailsException {
        return List.of();
    }

    @Override
    public List<Role> deactivateRoles(List<Role> roles) throws InvalidRoleDetailsException {
        return List.of();
    }

    @Override
    public Role addRole(Role role) throws InvalidRoleDetailsException {
        return null;
    }

    @Override
    public Role updateRole(Role role) throws InvalidRoleDetailsException {
        return null;
    }

    @Override
    public Role replaceRole(Role role) throws InvalidRoleDetailsException {
        return null;
    }

    @Override
    public Role activateRole(Role role) throws InvalidRoleDetailsException {
        return null;
    }

    @Override
    public Role deactivateRole(Role role) throws InvalidRoleDetailsException {
        return null;
    }

}
