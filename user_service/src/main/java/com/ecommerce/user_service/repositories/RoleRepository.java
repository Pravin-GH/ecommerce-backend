package com.ecommerce.user_service.repositories;

import com.ecommerce.user_service.models.Role;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    @Override @NonNull
    List<Role> findAll();
    @Override @NonNull
    Page<Role> findAll(@NonNull Pageable pageable);

    Optional<Role> findByIdAndRoleName(Long id, String roleName);
    Optional<Role> findByRoleName(String roleName);
    Optional<Role> findByRoleNameIgnoreCase(String roleName);

    @Override @NonNull
    <S extends Role> S save(@NonNull S role);

    @Override
    void delete(@NonNull Role entity);


}
