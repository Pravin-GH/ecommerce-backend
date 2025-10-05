package com.ecommerce.user_service.repositories;

import com.ecommerce.user_service.models.User;
import jakarta.persistence.Tuple;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @NonNull
    List<User> findAll();
    @Override @NonNull
    Page<User> findAll(@NonNull Pageable pageable);

    List<User> findAllByIsActiveIsTrue();
    Page<User> findAllByIsActiveIsTrue(Pageable pageable);
    List<User> findAllByIsActiveIsFalse();
    Page<User> findAllByIsActiveIsFalse(Pageable pageable);

    List<User> findAllByRoles_RoleName(String roleName);
    Page<User> findAllByRoles_RoleName(String roleName, Pageable pageable);

    List<User> findAllByRoles_RoleNameAndIsActiveTrue(String roleName);
    Page<User> findAllByRoles_RoleNameAndIsActiveTrue(String roleName, Pageable pageable);
    List<User> findAllByRoles_RoleNameAndIsActiveIsFalse(String roleName);
    Page<User> findAllByRoles_RoleNameAndIsActiveIsFalse(String roleName, Pageable pageable);

    Optional<User> findById(Long id);
    Optional<User> findByIdAndEmail(Long id, String email);
    Optional<User> findByEmailAndIsActiveIsTrue(String email);
    Optional<User> findByIdAndEmailAndIsActiveIsTrue(Long id, String email);
    Optional<User> findByEmail(String email);
    Optional<User> findByFirstNameAndLastName(String firstName, String lastName);
    Optional<User> findByEmailAndPassword(String email, String password);
    Optional<User> findByEmailAndPasswordAndIsActiveIsTrue(String email, String password);
    Page<User> findByFirstNameAndLastName(String firstName, String lastName, Pageable pageable);
    List<User> findByRoles_RoleName(String roleName);
    Page<User> findByRoles_RoleName(String roleName, Pageable pageable);

    @Query(value = "SELECT u.* FROM users u LEFT JOIN user_roles ur ON u.id = ur.user_id LEFT JOIN roles r ON r.id = " +
            "ur.role_id WHERE u.id = :userId", nativeQuery = true)
    User findByIdWithRolesNative(@Param("userId") Long userId);

    @Query("SELECT DISTINCT u FROM User u JOIN FETCH u.roles r WHERE r.roleName = :roleName")
    List<User> findUsersByRoleName(@Param("roleName") String roleName);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.roleName = :roleName")
    Page<User> findUsersByRoleName(@Param("roleName") String roleName, Pageable pageable);

    @Override @NonNull
    <S extends User> S save(@NonNull S user);

    void delete(@NonNull User user);

    List<User> findByFirstNameContaining(String name);
    Page<User> findByFirstNameContaining(String name, Pageable pageable);

    @Modifying
    @Transactional
    @Query(value = "UPDATE users SET password = :password WHERE id = :userId", nativeQuery = true)
    int updatePassword(@Param("userId") Long userId, @Param("password") String newPassword);

    @Query(value = "SELECT r.id as id, r.role_name as roleName, r.role_description as roleDescription, r.is_active as isActive FROM roles r INNER JOIN users_roles ur ON r.id = ur.role_id WHERE ur.user_id = :userId", nativeQuery = true)
    List<Tuple> findRolesByUserIdNative(@Param("userId") Long userId);

    @Query("select distinct u from User u left join fetch u.roles where u.id = :id")
    Optional<User> findByIdFetchRoles(@Param("id") Long id);

    @Query("select distinct u from User u left join fetch u.roles where u.email = :email")
    Optional<User> findByEmailFetchRoles(@Param("email") String email);
}
