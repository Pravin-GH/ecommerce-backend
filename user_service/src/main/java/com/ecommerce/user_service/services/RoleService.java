package com.ecommerce.user_service.services;

import com.ecommerce.user_service.exceptions.InvalidRoleDetailsException;
import com.ecommerce.user_service.models.Role;

public interface RoleService {
    Role createRole(Role role) throws InvalidRoleDetailsException;
    Role updateRole(Role role) throws InvalidRoleDetailsException;
    Role replaceRole(Role role) throws InvalidRoleDetailsException;
    Role deactivateRole(Role role) throws InvalidRoleDetailsException;
    Role activateRole(Role role) throws InvalidRoleDetailsException;
}
