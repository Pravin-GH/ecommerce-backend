package com.ecommerce.payment_service.repositories;

import com.ecommerce.payment_service.models.RefundDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefundDetailsRepository extends JpaRepository<RefundDetails, Long> {
    RefundDetails findByRefundTransactionId(String refundTransactionId);
}

