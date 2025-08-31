package com.ecommerce.user_service.repositories.ref;

import com.ecommerce.user_service.models.ref_model.PinCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PinCodeRepository extends JpaRepository<PinCode, Long> {
    Optional<PinCode> findByCodeIgnoreCase(String code);
}

