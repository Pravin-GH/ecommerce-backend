package com.ecommerce.order_service.repositories;

import com.ecommerce.order_service.models.OrderSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderSummaryRepository extends JpaRepository<OrderSummary, Long> {

    Optional<OrderSummary> findByOrderNumber(String orderNumber);
    List<OrderSummary> findByUserIdOrderByCreatedAtDesc(String userId);

}
