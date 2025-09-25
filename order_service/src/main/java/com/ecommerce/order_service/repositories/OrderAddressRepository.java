package com.ecommerce.order_service.repositories;

import com.ecommerce.order_service.models.OrderAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderAddressRepository extends JpaRepository<OrderAddress, Long> {
    // Latest by updatedAt; falls back to createdAt if updatedAt is null (handled by DB default or app logic)
    Optional<OrderAddress> findFirstByUserIdOrderByUpdatedAtDesc(Long userId);
    List<OrderAddress> findByUserIdOrderByUpdatedAtDesc(Long userId);
    List<OrderAddress> findByUserIdOrderByLastUsedAtDesc(Long userId);

    // For updates: fetch by id and user for ownership validation
    Optional<OrderAddress> findByIdAndUserId(Long id, Long userId);

    // Optional fast existence check
    boolean existsByIdAndUserId(Long id, Long userId);

}