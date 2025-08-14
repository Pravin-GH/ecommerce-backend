package com.ecommerce.order_service.repositories;

import com.ecommerce.order_service.models.OrderItem;
import com.ecommerce.order_service.models.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    /**
     * Counts how many times a user has purchased a specific product
     * @param userId The ID of the user
     * @param productId The ID of the product
     * @param statuses List of order statuses to consider as purchased (e.g., DELIVERED)
     * @return The count of purchased items
     */
    @Query("""
        SELECT COUNT(oi) 
        FROM OrderItem oi 
        WHERE oi.orderSummary.userId = :userId 
        AND oi.productId = :productId 
        AND oi.orderSummary.orderStatus IN :statuses
    """)
    int countPurchasedProductByUser(
        @Param("userId") String userId, 
        @Param("productId") String productId,
        @Param("statuses") List<OrderStatus> statuses
    );
    
    /**
     * Counts how many times a user has purchased each product in the given list
     * @param userId The ID of the user
     * @param productIds List of product IDs to check
     * @param statuses List of order statuses to consider as purchased (e.g., DELIVERED)
     * @return Map of product ID to purchase count
     */
    @Query("""
        SELECT oi.productId, COUNT(oi) as purchaseCount 
        FROM OrderItem oi 
        WHERE oi.orderSummary.userId = :userId 
        AND oi.productId IN :productIds 
        AND oi.orderSummary.orderStatus IN :statuses
        GROUP BY oi.productId
    """)
    List<Object[]> countPurchasedProductsByUser(
        @Param("userId") String userId, 
        @Param("productIds") List<String> productIds,
        @Param("statuses") List<OrderStatus> statuses
    );
    
    /**
     * Finds all order items for a specific order
     * @param orderId The ID of the order
     * @return List of order items for the specified order
     */
    List<OrderItem> findByOrderSummaryId(Long orderId);
}
