package com.ecommerce.user_service.repositories;

import com.ecommerce.user_service.models.Role;
import jakarta.persistence.Tuple;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    @Override @NonNull
    List<Role> findAll();
    @Override @NonNull
    Page<Role> findAll(@NonNull Pageable pageable);

    @Query("SELECT DISTINCT r FROM Role r LEFT JOIN FETCH r.users WHERE r.id = :roleId")
    Optional<Role> findByIdWithUsers(@Param("roleId") Long roleId);

    @Query(value = "SELECT r.* FROM roles r LEFT JOIN user_roles ur ON r.id = ur.role_id LEFT JOIN users u ON u.id = ur.user_id WHERE r.id = :roleId", nativeQuery = true)
    Role findByIdWithUsersNative(@Param("roleId") Long roleId);

    Optional<Role> findByIdAndRoleName(Long id, String roleName);
    Optional<Role> findByRoleName(String roleName);
    Optional<Role> findByRoleNameIgnoreCase(String roleName);

/*
    @Override @NonNull
    <S extends Role> S save(@NonNull S role);
*/

    @Override
    void delete(@NonNull Role entity);


    List<Role> findAllByIsActiveIsTrue();

    List<Role> findAllByIsActiveIsFalse();

    List<Role> findAllByUsers_Id(Long userId);

    List<Role> findAllByUsers_Email(String email);

    @Query(value = "SELECT u.id as id, u.title as title, u.first_name as firstName, u.last_name as lastName, u.email as email, u.phone as phone, u.is_active as isActive FROM users u INNER JOIN mtm_users_roles ur ON u.id = ur.user_id WHERE ur.role_id = :roleId", nativeQuery = true)
    List<Tuple> findUsersByRoleIdNative(@Param("roleId") Long roleId);
}
