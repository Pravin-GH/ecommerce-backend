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
    @Query(value = """
        SELECT COUNT(*) 
        FROM order_items oi 
        JOIN order_summary os ON oi.order_id = os.id 
        WHERE os.user_id = :userId 
        AND oi.product_id = :productId 
        AND os.order_status IN :statuses
    """, nativeQuery = true)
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
    @Query(value = """
        SELECT oi.product_id, COUNT(*) as purchaseCount 
        FROM order_items oi 
        JOIN order_summary os ON oi.order_id = os.id 
        WHERE os.user_id = :userId 
        AND oi.product_id IN (:productIds) 
        AND os.order_status IN (:statuses)
        GROUP BY oi.product_id
    """, nativeQuery = true)
    List<Object[]> countPurchasedProductsByUser(
        @Param("userId") String userId, 
        @Param("productIds") List<String> productIds,
        @Param("statuses") List<OrderStatus> statuses
    );
    
    List<OrderItem> findByOrderSummaryId(Long orderId);
    
    @Query("SELECT oi FROM order_items oi WHERE oi.replacedItemId = :itemId ORDER BY oi.replacementSequence")
    List<OrderItem> findReplacementsByItemId(@Param("itemId") Long itemId);
    
    @Query("SELECT oi FROM order_items oi WHERE oi.orderSummary.id = :orderId AND oi.isReplacement = true")
    List<OrderItem> findReplacementItemsByOrderId(@Param("orderId") Long orderId);
}
