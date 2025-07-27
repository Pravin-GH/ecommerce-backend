package com.ecommerce.user_service.services;

import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.repositories.RoleRepository;
import org.springframework.stereotype.Service;

@Service
public class RoleServiceImpl implements RoleService {

    RoleRepository roleRepository;

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public Role createRole(Role role) {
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
    public Role softDeleteRole(Role role) {
        return null;
    }
}
