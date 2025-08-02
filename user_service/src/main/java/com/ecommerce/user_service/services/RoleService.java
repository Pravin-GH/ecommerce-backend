package com.ecommerce.user_service.services;

import com.ecommerce.user_service.exceptions.InvalidRoleDetailsException;
import com.ecommerce.user_service.models.Role;

public interface RoleService {
    Role createRole(Role role) throws InvalidRoleDetailsException;
    Role updateRole(Long id, Role role) throws InvalidRoleDetailsException;
    Role replaceRole(Long id, Role role) throws InvalidRoleDetailsException;
    Role deactivateRole(Long id, Role role) throws InvalidRoleDetailsException;
    Role activateRole(Long id, Role role) throws InvalidRoleDetailsException;

    Role getRoleById(Long roleId) throws InvalidRoleDetailsException;
    Role getRoleByIdWithUsers(Long roleId) throws InvalidRoleDetailsException;
    Role getRoleByRoleName(String roleName) throws InvalidRoleDetailsException;
    Role getRoleByIdAndRoleName(Long roleId, String roleName) throws InvalidRoleDetailsException;
}
