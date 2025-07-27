package com.ecommerce.user_service.services;

import com.ecommerce.user_service.models.Role;

public interface RoleService {
    Role createRole(Role role);
    Role updateRole(Role role);
    Role replaceRole(Role role);
    Role softDeleteRole(Role role);

}
