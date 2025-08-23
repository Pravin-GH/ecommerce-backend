package com.ecommerce.user_service.services;

import com.ecommerce.user_service.exceptions.InvalidRoleDetailsException;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.repositories.RoleRepository;
import jakarta.persistence.Tuple;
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
        role.setId(null);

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
        List<Tuple> userRows = roleRepository.findUsersByRoleIdNative(roleId);
        List<User> users = new ArrayList<>();
        for (Tuple tuple : userRows) {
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
        System.out.println("[DEBUG] Users for roleId " + roleId + ": " + users.size());
        role.setUsers(users);
        return role;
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
