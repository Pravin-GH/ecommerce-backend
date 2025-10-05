package com.ecommerce.user_service.repositories;

import com.ecommerce.user_service.models.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SecurityRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByTokenAndValidByBeforeAndIsActiveIsTrue(String token, Long validByBefore);
    Optional<UserSession> findByTokenAndIsActiveIsTrue(String token);
    Optional<UserSession> findByEmailAndIsActiveIsTrue(String email);
    Optional<UserSession> findByUserIdAndIsActiveIsTrue(Long userId);

//    <S extends UserSession> S save(UserSession userSession);

}
