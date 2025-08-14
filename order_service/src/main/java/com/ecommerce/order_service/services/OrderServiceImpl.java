package com.ecommerce.order_service.services;

import com.ecommerce.order_service.dtos.CreateOrderReqDto;
import com.ecommerce.order_service.dtos.OrderResDto;
import com.ecommerce.order_service.exceptions.InvalidOrderDetailsException;
import com.ecommerce.order_service.exceptions.OrderNotFoundException;
import com.ecommerce.order_service.mappers.OrderMapper;
import com.ecommerce.order_service.models.*;
import com.ecommerce.order_service.repositories.OrderItemRepository;
import com.ecommerce.order_service.repositories.OrderSummaryRepository;
import com.ecommerce.order_service.utils.OrderCalculator;
import com.ecommerce.order_service.utils.OrderNumberGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderSummaryRepository orderSummaryRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderCalculator orderCalculator;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResDto createOrder(CreateOrderReqDto createOrderReqDto) throws InvalidOrderDetailsException {
        // Validate request
        if (createOrderReqDto == null || createOrderReqDto.getItems() == null || createOrderReqDto.getItems().isEmpty()) {
            throw new InvalidOrderDetailsException("Order must contain at least one item");
        }

        // Create order summary
        OrderSummary order = new OrderSummary();
        order.setOrderNumber(OrderNumberGenerator.generateOrderNumber());
        order.setUserId(createOrderReqDto.getUserId());
        order.setOrderStatus(OrderStatus.CREATED);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setShipmentStatus(ShipmentStatus.PENDING);
        order.setShippingAddress(createOrderReqDto.getShippingAddress());
        order.setBillingAddress(createOrderReqDto.getBillingAddress());
        order.setCreatedAt(java.time.LocalDateTime.now());
        order.setUpdatedAt(java.time.LocalDateTime.now());

        // Create order items
        List<OrderItem> orderItems = createOrderReqDto.getItems().stream()
                .map(itemDto -> createOrderItem(itemDto, order))
                .collect(java.util.stream.Collectors.toList());

        // Calculate and set order totals
        orderCalculator.calculateOrderTotals(order, orderItems);
        
        // Save order and items
        OrderSummary savedOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        
        log.info("Created order with id: {}", savedOrder.getId());
        return orderMapper.mapToOrderResponse(savedOrder);
    }
    

    @Override
    @Transactional(readOnly = true)
    public OrderResDto getOrder(Long orderId) {
        log.info("Fetching order with ID: {}", orderId);
        
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));
                
        log.debug("Found order with ID: {}", orderId);
        return orderMapper.mapToOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResDto updateOrderStatus(Long orderId, OrderStatus newStatus) {
        log.info("Updating status for order ID: {} to {}", orderId, newStatus);
        
        // 1. Fetch the order
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));
        
        // 2. Validate the status transition
        validateStatusTransition(order.getOrderStatus(), newStatus);
        
        // 3. Update the order status
        OrderStatus previousStatus = order.getOrderStatus();
        order.setOrderStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());
        
        // 4. Update order items status if needed
        updateOrderItemsStatus(orderId, newStatus);
        
        // 5. Save the changes
        OrderSummary updatedOrder = orderSummaryRepository.save(order);
        
        log.info("Updated order ID: {} status from {} to {}", 
                orderId, previousStatus, newStatus);
                
        return orderMapper.mapToOrderResponse(updatedOrder);
    }
    
    /**
     * Validates if the status transition is allowed
     */
    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == newStatus) {
            throw new IllegalStateException("Order is already in status: " + currentStatus);
        }
        
        // Special case for CANCELLED status - only allow from certain statuses
        if (newStatus == OrderStatus.CANCELLED) {
            if (currentStatus.isPONC()) { // PONC = Paid Or Non-Cancellable
                throw new IllegalStateException(
                    String.format("Cannot cancel order in %s status", currentStatus));
            }
            return;
        }
        
        // Use the enum's validation if available
        if (!currentStatus.isValidStatusTransition(newStatus)) {
            throw new IllegalStateException(
                String.format("Invalid status transition from %s to %s", currentStatus, newStatus));
        }
    }
    
    /**
     * Updates the status of all items in an order
     */
    private void updateOrderItemsStatus(Long orderId, OrderStatus newStatus) {
        List<OrderItem> items = orderItemRepository.findByOrderSummaryId(orderId);
        if (items == null || items.isEmpty()) {
            log.warn("No order items found for order ID: {}", orderId);
            return;
        }
        
        // Map order status to item status
        OrderItemStatus itemStatus = mapToItemStatus(newStatus);
        if (itemStatus == null) {
            return; // No corresponding item status update needed
        }
        
        // Update all items
        items.forEach(item -> {
            item.setItemStatus(itemStatus);
            item.setUpdatedAt(LocalDateTime.now());
        });
        
        orderItemRepository.saveAll(items);
    }
    
    private OrderItemStatus mapToItemStatus(OrderStatus orderStatus) {
        return switch (orderStatus) {
            case ON_HOLD -> OrderItemStatus.ON_HOLD;
            case SHIPPED -> OrderItemStatus.SHIPPED;
            case DELIVERED -> OrderItemStatus.DELIVERED;
            case CANCELLED -> OrderItemStatus.CANCELLED;
            case RETURNED -> OrderItemStatus.RETURNED;
            case REFUNDED -> OrderItemStatus.REFUNDED;
            default -> null; // No corresponding item status
        };
    }

    @Override
    @Transactional
    public OrderResDto cancelOrder(Long orderId) {
        log.info("Processing cancellation for order ID: {}", orderId);
        
        // 1. Fetch the order with its items
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));
        
        // 2. Validate if order can be cancelled
        validateOrderCanBeCancelled(order);
        
        // 3. Update order status to CANCELLED
        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        
        // 4. Update all order items to CANCELLED status
        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        orderItems.forEach(item -> {
            item.setItemStatus(OrderItemStatus.CANCELLED);
            item.setUpdatedAt(LocalDateTime.now());
        });
        
        // 5. Save the changes
        OrderSummary cancelledOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        
        log.info("Successfully cancelled order ID: {}", orderId);
        return orderMapper.mapToOrderResponse(cancelledOrder);
    }
    
    /**
     * Validates if an order can be cancelled
     * @param order The order to validate
     * @throws IllegalStateException if the order cannot be cancelled
     */
    private void validateOrderCanBeCancelled(OrderSummary order) {
        // Cannot cancel already cancelled orders
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order is already cancelled");
        }

        // Cannot cancel orders that are already shipped or delivered
        if (order.getOrderStatus().isPONC()) {
            throw new IllegalStateException(
                String.format("Cannot cancel order in %s status", order.getOrderStatus())
            );
        }
        
        // Add any additional business rules here
        // For example, check if cancellation is within the allowed time window
        // or if the order is already being processed
    }

    @Override
    public OrderResDto processPayment(Long orderId) {
        return null;
    }

    @Override
    public OrderResDto shipOrder(Long orderId) {
        return null;
    }

    @Override
    public OrderResDto deliverOrder(Long orderId) {
        return null;
    }

    @Override
    public OrderResDto returnOrder(Long orderId) {
        return null;
    }

    @Override
    public OrderResDto refundOrder(Long orderId) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResDto getOrderByNumber(String orderNumber) {
        log.info("Fetching order with number: {}", orderNumber);
        
        OrderSummary order = orderSummaryRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with number: " + orderNumber));
                
        log.debug("Found order with number: {}", orderNumber);
        return orderMapper.mapToOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResDto> getUserOrders(String userId) {
        log.info("Fetching all orders for user ID: {}", userId);
        
        List<OrderSummary> userOrders = orderSummaryRepository.findByUserIdOrderByCreatedAtDesc(userId);
        log.debug("Found {} orders for user ID: {}", userOrders.size(), userId);
        
        return userOrders.stream()
                .map(orderMapper::mapToOrderResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<OrderResDto> getAllOrders() {
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> hasUserPurchasedProduct(String userId, String productId) {
        log.debug("Checking if user {} has purchased product {}", userId, productId);
        
        // Consider an order as purchased if it's in one of these statuses
        List<OrderStatus> purchasedStatuses = List.of(
            OrderStatus.DELIVERED
        );
        
        int purchaseCount = orderItemRepository.countPurchasedProductByUser(
            userId, 
            productId, 
            purchasedStatuses
        );
        
        log.debug("User {} has purchased product {} {} times", userId, productId, purchaseCount);
        Map<String, Integer> result = new HashMap<>();
        result.put(productId, purchaseCount > 0 ? 1 : 0);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> hasUserPurchasedProducts(String userId, List<String> productIds) {
        log.debug("Checking purchased products for user {} from product list: {}", userId, productIds);
        
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }
        
        // Consider an order as purchased if it's in one of these statuses
        List<OrderStatus> purchasedStatuses = List.of(
            OrderStatus.DELIVERED
        );
        
        // Get purchase counts for all requested products
        List<Object[]> purchaseCounts = orderItemRepository.countPurchasedProductsByUser(
            userId,
            productIds,
            purchasedStatuses
        );
        
        // Convert the result to a map of productId -> purchase count (1 if purchased, 0 if not)
        Map<String, Integer> result = purchaseCounts.stream()
            .collect(Collectors.toMap(
                arr -> (String) arr[0],  // productId
                arr -> 1,                // 1 if purchased
                (existing, replacement) -> 1  // if duplicate, keep 1
            ));
        
        // Add entries for products not found in the results (with count 0)
        productIds.forEach(id -> result.putIfAbsent(id, 0));
        
        log.debug("Purchase status for user {}: {}", userId, result);
        return result;
    }

    private OrderItem createOrderItem(CreateOrderReqDto.OrderItemReqDto itemDto, OrderSummary order) {
        OrderItem item = new OrderItem();
        item.setOrderSummary(order);
        item.setProductId(itemDto.getProductId());
        item.setProductSku(itemDto.getSku());
        item.setProductName(itemDto.getProductName());
        item.setQuantity(itemDto.getQuantity());
        item.setUnitPrice(itemDto.getUnitPrice());
        item.setDiscountAmount(itemDto.getDiscount());
        item.setTaxAmount(itemDto.getTax());
        item.setTotalPrice(orderCalculator.calculateItemTotal(
                itemDto.getUnitPrice(),
                itemDto.getQuantity(),
                itemDto.getDiscount(),
                itemDto.getTax()
        ));
        item.setItemStatus(OrderItemStatus.ORDERED);
        return item;
    }

}
