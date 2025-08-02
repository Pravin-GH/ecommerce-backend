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
            List<Object[]> roleRows = userRepository.findRolesByUserIdNative(user.getId());
            List<Role> roles = new ArrayList<>();
            for (Object[] row : roleRows) {
                Role role = new Role();
                if (row.length > 1 && row[0] instanceof Number && row[1] instanceof Boolean) {
                    role.setId(((Number)row[0]).longValue());
                    role.setIsActive((Boolean)row[1]);
                    role.setRoleName((String)row[4]);
                    role.setRoleDescription((String)row[5]);
                } else if (row.length > 1 && row[0] instanceof Boolean && row[1] instanceof Number) {
                    role.setIsActive((Boolean)row[0]);
                    role.setId(((Number)row[1]).longValue());
                    role.setRoleName((String)row[4]);
                    role.setRoleDescription((String)row[5]);
                }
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
        List<Object[]> roleRows = userRepository.findRolesByUserIdNative(id);
        List<Role> roles = new ArrayList<>();
        for (Object[] row : roleRows) {
            System.out.println("[DEBUG] Role row types: " + java.util.Arrays.toString(java.util.Arrays.stream(row).map(o -> o == null ? "null" : o.getClass().getName()).toArray()));
            Role role = mapRoleFromRow(row);
            roles.add(role);
        }
        System.out.println("[DEBUG] Roles for userId " + id + ": " + roles.size());
        user.setRoles(roles);
        return user;
    }

    // Helper method to map Object[] to Role (minimal, non-recursive, only basic fields)
    private Role mapRoleFromRow(Object[] row) {
        Role role = new Role();
        // MySQL/MariaDB returns columns as: is_active, id, created_at, updated_at, role_name, role_description
        role.setIsActive((Boolean)row[0]);
        role.setId(((Number)row[1]).longValue());
        // role.setCreatedAt(((Number)row[2]).longValue()); // if you want to use
        // role.setUpdatedAt(((Number)row[3]).longValue()); // if you want to use
        role.setRoleName((String)row[4]);
        role.setRoleDescription((String)row[5]);
        // Do NOT set users to avoid circular reference
        return role;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsersWithRoles() {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            List<Object[]> roleRows = userRepository.findRolesByUserIdNative(user.getId());
            System.out.println("[DEBUG] Role rows for userId " + user.getId() + ": " + java.util.Arrays.toString(roleRows.toArray()));
            List<Role> roles = new ArrayList<>();
            for (Object[] row : roleRows) {
                System.out.println("[DEBUG] Role row for userId " + user.getId() + ": " + java.util.Arrays.toString(row));
                Role role = new Role();
                // Defensive: MySQL/MariaDB native query returns columns as Object[] in order: id, is_active, created_at, updated_at, role_name, role_description
                // But your mapRoleFromRow expects: is_active, id, created_at, updated_at, role_name, role_description
                // Let's try both ways for robustness:
                if (row.length > 1 && row[0] instanceof Number && row[1] instanceof Boolean) {
                    // id, is_active, ...
                    role.setId(((Number)row[0]).longValue());
                    role.setIsActive((Boolean)row[1]);
                    role.setRoleName((String)row[4]);
                    role.setRoleDescription((String)row[5]);
                } else if (row.length > 1 && row[0] instanceof Boolean && row[1] instanceof Number) {
                    // is_active, id, ...
                    role.setIsActive((Boolean)row[0]);
                    role.setId(((Number)row[1]).longValue());
                    role.setRoleName((String)row[4]);
                    role.setRoleDescription((String)row[5]);
                }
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
            List<Object[]> userRows = roleRepository.findUsersByRoleIdNative(role.getId());
            System.out.println("[DEBUG] User rows for roleId " + role.getId() + ": " + java.util.Arrays.toString(userRows.toArray()));
            List<User> users = new ArrayList<>();
            for (Object[] row : userRows) {
                System.out.println("[DEBUG] User row for roleId " + role.getId() + ": " + java.util.Arrays.toString(row));
                User user = new User();
                // Defensive: If row[3] is id, row[8] is email, row[9] is firstName, row[10] is lastName, row[15] is phone
                try {
                    user.setId(row[3] != null ? Long.valueOf(row[3].toString()) : null);
                    user.setIsActive(row[0] != null ? (Boolean)row[0] : null);
                    user.setEmail((String)row[8]);
                    user.setFirstName((String)row[9]);
                    user.setLastName((String)row[10]);
                    user.setPhone(row.length > 15 ? (String)row[15] : null);
                } catch (Exception e) {
                    System.out.println("[DEBUG] Mapping error for user row: " + java.util.Arrays.toString(row) + " - " + e);
                }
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
            List<Object[]> userRows = roleRepository.findUsersByRoleIdNative(role.getId());
            List<User> users = new ArrayList<>();
            for (Object[] row : userRows) {
                User user = mapUserFromRow(row);
                users.add(user);
            }
            role.setUsers(users);
        }
        return roles;
    }

    // Helper method to map Object[] to User (minimal, non-recursive, only basic fields)
    private User mapUserFromRow(Object[] row) {
        User user = new User();
        // MySQL/MariaDB returns columns as: is_active, id, created_at, updated_at, email, first_name, last_name, password
        user.setIsActive((Boolean)row[0]);
        user.setId(((Number)row[1]).longValue());
        // user.setCreatedAt(((Number)row[2]).longValue()); // if you want to use
        // user.setUpdatedAt(((Number)row[3]).longValue()); // if you want to use
        user.setEmail((String)row[4]);
        user.setFirstName((String)row[5]);
        user.setLastName((String)row[6]);
        user.setPassword((String)row[7]);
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
