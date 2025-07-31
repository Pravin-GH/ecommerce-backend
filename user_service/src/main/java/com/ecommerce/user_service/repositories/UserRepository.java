package com.ecommerce.user_service.repositories;

import com.ecommerce.user_service.models.User;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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


//    List<User> findByRoleUsers_RoleName(String roleName);

    @Query("SELECT u FROM users u JOIN u.roles r WHERE r.roleName = :roleName")
    List<User> findUsersByRoleName(@Param("roleName") String roleName);

    @Query("SELECT u FROM users u JOIN u.roles r WHERE r.roleName = :roleName")
    Page<User> findUsersByRoleName(String roleName, Pageable pageable);

    @Override @NonNull
    <S extends User> S save(@NonNull S user);

    void delete(@NonNull User user);

    List<User> findByFirstNameContaining(String name);
    Page<User> findByFirstNameContaining(String name, Pageable pageable);

//    @Query(value = "SELECT * FROM users WHERE LOWER(first_name) LIKE LOWER(concat('%', :name, '%'))", nativeQuery = true)
//    @Query("SELECT u FROM users u WHERE LOWER(u.firstName) LIKE LOWER(concat('%', :name, '%'))")
//    List<User> findUsersByFirstNameContaining(@Param("name") String name);
//    @Query("SELECT u FROM users u WHERE LOWER(u.firstName) LIKE LOWER(concat('%', :name, '%'))")
//    Page<User> findUsersByFirstNameContaining(@Param("name") String name, Pageable pageable);

    @Modifying @Query("UPDATE users u SET u.password = :password WHERE u.id = :userId")
    /*int*/ boolean updatePassword(@Param("userId") Long userId, @Param("password") String newPassword);



//    List<User> findByFirstNameContainingIgnoreCase(String namePart);
//    List<User> findByLastNameContainingIgnoreCase(String namePart);
//    List<User> findByEmailEndingWith(String domain);
//    boolean existsByEmail(String email);
//    List<User> findByCreatedAtAfter(Long timestamp);
//    List<User> findByIsActiveTrue();
//    @Query("SELECT COUNT(u) FROM users u JOIN u.roles r WHERE r.roleName = :roleName")
//    long countByRoleName(@Param("roleName") String roleName);
//    @Query("SELECT u FROM users u WHERE u.isActive = true")
//    List<User> findAllActiveUsers();

}
