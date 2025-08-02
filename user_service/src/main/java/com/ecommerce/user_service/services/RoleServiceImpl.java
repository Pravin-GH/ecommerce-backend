package com.ecommerce.user_service.services;

import com.ecommerce.user_service.exceptions.InvalidRoleDetailsException;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.repositories.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class RoleServiceImpl implements RoleService {

    RoleRepository roleRepository;

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public Role createRole(Role role) throws InvalidRoleDetailsException {
        validateCreateRoleDetails(role);

        return roleRepository.save(role);
    }

    @Override
    public Role updateRole(Long id, Role role) throws InvalidRoleDetailsException {

        Role existingRole = validateUpdateReplaceRoleDetails(id, role);

        if(role.getRoleDescription() != null) existingRole.setRoleDescription(role.getRoleDescription());
        existingRole.setIsActive(role.getIsActive());
        return roleRepository.save(existingRole);
    }

    @Override
    public Role replaceRole(Long id, Role role) throws InvalidRoleDetailsException {

        Role existingRole = validateUpdateReplaceRoleDetails(id, role);

        return roleRepository.save(existingRole);
    }

    @Override
    public Role deactivateRole(Long id, Role role) throws InvalidRoleDetailsException {
        Role existingRole = validateUpdateReplaceRoleDetails(id, role);

        existingRole.setIsActive(false);
        return roleRepository.save(existingRole);
    }

    @Override
    public Role activateRole(Long id, Role role) throws InvalidRoleDetailsException {
        Role existingRole = validateUpdateReplaceRoleDetails(id, role);
        existingRole.setIsActive(true);

        return roleRepository.save(existingRole);
    }

    @Override
    public Role getRoleById(Long roleId) throws InvalidRoleDetailsException {
        Optional<Role> roleOptional = roleRepository.findById(roleId);
        if(roleOptional.isEmpty()) throw new InvalidRoleDetailsException("Role Id: " + roleId + " not found.");

        return roleOptional.get();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Role getRoleByIdWithUsers(Long roleId) throws InvalidRoleDetailsException {
        Role role = roleRepository.findByIdWithUsersNative(roleId);
        if (role == null) throw new InvalidRoleDetailsException("Role Id: " + roleId + " not found.");
        // Fetch users for this role
        List<Object[]> userRows = roleRepository.findUsersByRoleIdNative(roleId);
        List<User> users = new ArrayList<>();
        for (Object[] row : userRows) {
            User user = mapUserFromRow(row);
            users.add(user);
        }
        System.out.println("[DEBUG] Users for roleId " + roleId + ": " + users.size());
        role.setUsers(users);
        return role;
    }

    // Helper method to map Object[] to User (minimal, non-recursive, only basic fields)
    private User mapUserFromRow(Object[] row) {
        User user = new User();
        user.setIsActive(row[0] != null ? (row[0] instanceof Boolean ? (Boolean)row[0] : row[0] instanceof Number ? ((Number)row[0]).intValue() != 0 : ((byte[])row[0])[0] != 0) : null);
        user.setIsVerified(row[1] != null ? (row[1] instanceof Boolean ? (Boolean)row[1] : row[1] instanceof Number ? ((Number)row[1]).intValue() != 0 : ((byte[])row[1])[0] != 0) : null);
        user.setCreatedAt(row[2] != null ? ((Number)row[2]).longValue() : null);
        user.setId(((Number)row[3]).longValue());
        user.setUpdatedAt(row[4] != null ? ((Number)row[4]).longValue() : null);
        // user_type_id is row[5] (skip for now)
        user.setAddress((String)row[6]);
        user.setCity((String)row[7]);
        user.setEmail((String)row[8]);
        user.setFirstName((String)row[9]);
        user.setLastName((String)row[10]);
        user.setPassword(null); // never expose password
        user.setPhone((String)row[12]);
        user.setState((String)row[13]);
        user.setTitle((String)row[14]);
        user.setZipCode((String)row[15]);
        user.setProfession((String)row[16]);
        // Do NOT set roles to avoid circular reference
        return user;
    }

    @Override
    public Role getRoleByRoleName(String roleName) throws InvalidRoleDetailsException {
        
        Optional<Role> roleOptional = roleRepository.findByRoleName(roleName);
        if(roleOptional.isEmpty()) throw new InvalidRoleDetailsException("Role " + roleName + " not found.");

        return roleOptional.get();
    }

    @Override
    public Role getRoleByIdAndRoleName(Long roleId, String roleName) throws InvalidRoleDetailsException {
        Optional<Role> roleOptional = roleRepository.findByIdAndRoleName(roleId, roleName);
        if(roleOptional.isEmpty()) throw new InvalidRoleDetailsException("Role " + roleName + " not found.");

        return roleOptional.get();
    }

    private void validateCreateRoleDetails(Role role) throws InvalidRoleDetailsException {
        String errors = role.validateCreateRole();
        if(errors != null && !errors.isEmpty()) throw new InvalidRoleDetailsException(errors);

        Optional<Role> roleOptional = roleRepository.findByRoleName(role.getRoleName());
        if(roleOptional.isPresent()) throw new InvalidRoleDetailsException("Role " + role.getRoleName() + " already exists.");
    }

    private Role validateUpdateReplaceRoleDetails(Long id, Role role) throws InvalidRoleDetailsException {
        if(id == null || id < 0) throw new InvalidRoleDetailsException("Role id provided cannot be null or negative.");
        if(!id.equals(role.getId())) throw new InvalidRoleDetailsException("Role id in request body does not match the ID in the URL.");

        String errors = role.validateUpdateReplaceRole();
        if(errors != null && !errors.isEmpty()) throw new InvalidRoleDetailsException(errors);

        Optional<Role> roleOptional = roleRepository.findByIdAndRoleName(id, role.getRoleName());
        if(roleOptional.isEmpty()) throw new InvalidRoleDetailsException("Role Id: " + id + ", Role Name: " + role.getRoleName() + " not " + "found.");

        return roleOptional.get();
    }
}
