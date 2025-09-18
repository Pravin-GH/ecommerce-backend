package com.ecommerce.order_service.services;

import com.ecommerce.order_service.configs.ApplicationConfig;
import com.ecommerce.order_service.dtos.*;
import com.ecommerce.order_service.events.OrderEventPublisher;
import com.ecommerce.order_service.exceptions.InvalidDetailsException;
import com.ecommerce.order_service.exceptions.InvalidOrderDetailsException;
import com.ecommerce.order_service.exceptions.OrderNotFoundException;
import com.ecommerce.order_service.mappers.OrderMapper;
import com.ecommerce.order_service.model.OrderEvent;
import com.ecommerce.order_service.model.OrderEventType;
import com.ecommerce.order_service.models.*;
import com.ecommerce.order_service.repositories.OrderAddressRepository;
import com.ecommerce.order_service.repositories.OrderItemRepository;
import com.ecommerce.order_service.repositories.OrderSummaryRepository;
import com.ecommerce.order_service.utils.OrderCalculator;
import com.ecommerce.order_service.utils.OrderNumberGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.ecommerce.order_service.dtos.ShippingDetailsDto;
import com.ecommerce.order_service.exceptions.InvalidOrderStateException;
//import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.ecommerce.order_service.utils.OrderItemStatusValidator;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderSummaryRepository orderSummaryRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderAddressRepository orderAddressRepository;
    private final OrderCalculator orderCalculator;
    private final OrderMapper orderMapper;
    private RestTemplate restTemplate;
    OrderEventPublisher eventPublisher;

    @Autowired
    public OrderServiceImpl(OrderSummaryRepository orderSummaryRepository, OrderItemRepository orderItemRepository,
                            OrderCalculator orderCalculator, OrderMapper orderMapper,
                            OrderAddressRepository orderAddressRepository, RestTemplate restTemplate,
                            OrderEventPublisher eventPublisher) {
        this.orderSummaryRepository = orderSummaryRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderCalculator = orderCalculator;
        this.orderMapper = orderMapper;
        this.orderAddressRepository = orderAddressRepository;
        this.restTemplate = restTemplate;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public CreateOrderResDto createOrder(CreateOrderReqDto createOrderReqDto) throws InvalidOrderDetailsException {
        log.info("Creating new order for user: {}", createOrderReqDto != null ? createOrderReqDto.getUserId() : "unknown");
        
        validateCreateOrderRequest(createOrderReqDto);
        
        try {
            OrderSummary order = new OrderSummary();
            order.setOrderNumber(OrderNumberGenerator.generateOrderNumber());
            order.setUserId(createOrderReqDto.getUserId());
            order.setOrderStatus(OrderStatus.SUBMITTED);
            order.setTotalItems((long) createOrderReqDto.getItems().size());
            order.setTotalOrderAmount(BigDecimal.ZERO);
            order.setPaymentStatus(PaymentStatus.PENDING);
            order.setShipmentStatus(ShipmentStatus.PENDING);
            order.setPaymentMethod(createOrderReqDto.getPaymentMethod());
            order.setPromoCode(createOrderReqDto.getPromoCode());
            order.setNotes(createOrderReqDto.getNotes());
            order.setUserId(createOrderReqDto.getUserId());
            order.setUserName(createOrderReqDto.getUserName());
            order.setEmail(createOrderReqDto.getEmail());
            order.setPhone(createOrderReqDto.getPhone());

            // 3. Set addresses with validation
//            setOrderAddresses(order, createOrderReqDto.getBillingAddress(), createOrderReqDto.getShippingAddress());
            setOrderAddressesFromDto(order, createOrderReqDto.getBillingAddressId(),
                    createOrderReqDto.getShippingAddressId());

            // 4. Create and validate order items
            List<OrderItem> orderItems = createAndValidateOrderItems(createOrderReqDto.getItems(), order);
            
            // 5. Calculate and set order totals
            orderCalculator.calculateOrderTotals(order, orderItems);
            
            // 6. Set timestamps
            LocalDateTime now = LocalDateTime.now();
            order.setCreatedAt(now);
            order.setUpdatedAt(now);
            
            // 7. Save order and items
            OrderSummary savedOrder = orderSummaryRepository.save(order);
            orderItemRepository.saveAll(orderItems);

            
            log.info("Successfully created order with id: {} and number: {}", 
                    savedOrder.getId(), savedOrder.getOrderNumber());
            
            // 8. Prepare response
            CreateOrderResDto response = new CreateOrderResDto();
            response.setOrderResDto(orderMapper.mapToOrderResponse(savedOrder));
            
            // 9. Generate payment link if payment is required
            if (order.getTotalAmountToPay().compareTo(BigDecimal.ZERO) > 0) {
                generateAndSetPaymentLink(savedOrder, response);
            }

            return response;
            
        } catch (Exception e) {
            log.error("Error creating order: {}", e.getMessage(), e);
            throw new InvalidOrderDetailsException("Failed to create order: " + e.getMessage(), e);
        }
    }
    
    private void validateCreateOrderRequest(CreateOrderReqDto createOrderReqDto) {
        if (createOrderReqDto == null) {
            throw new InvalidOrderDetailsException("Order request cannot be null");
        }
        
        if (createOrderReqDto.getItems() == null || createOrderReqDto.getItems().isEmpty()) {
            throw new InvalidOrderDetailsException("Order must contain at least one item");
        }
        
        if (createOrderReqDto.getUserId() == null || createOrderReqDto.getUserId().trim().isEmpty()) {
            throw new InvalidOrderDetailsException("User ID is required");
        }
        
        if (createOrderReqDto.getBillingAddress() == null) {
            throw new InvalidOrderDetailsException("Billing address is required");
        }
        
        if (createOrderReqDto.getShippingAddress() == null) {
            throw new InvalidOrderDetailsException("Shipping address is required");
        }
        
        if (createOrderReqDto.getPaymentMethod() == null) {
            throw new InvalidOrderDetailsException("Payment method is required");
        }
    }
    

    private void setOrderAddressesFromDto(OrderSummary order, Long billingAddressId,
                                         Long shippingAddressId) {
        // Set billing address directly from DTO
//        order.setBillingAddressId(AddressMapper.toEntity(billingAddress));
        order.setBillingAddressId(billingAddressId);

        // Set shipping address - use billing address if they are the same
//        order.setShippingAddress(AddressMapper.toEntity(shippingAddress));
        order.setShippingAddressId(shippingAddressId);
    }

    private List<OrderItem> createAndValidateOrderItems(List<CreateOrderReqDto.OrderItemReqDto> itemDtos, OrderSummary order) {
        return itemDtos.stream()
            .peek(this::validateOrderItem)
            .map(itemDto -> createOrderItem(itemDto, order))
            .collect(Collectors.toList());
    }
    
    private void validateOrderItem(CreateOrderReqDto.OrderItemReqDto itemDto) {
        if (itemDto.getProductId() == null || itemDto.getProductId().trim().isEmpty()) {
            throw new InvalidOrderDetailsException("Product ID is required for all items");
        }
        
        if (itemDto.getQuantity() <= 0) {
            throw new InvalidOrderDetailsException("Quantity must be greater than 0 for product: " + itemDto.getProductId());
        }
        
        if (itemDto.getUnitPrice() == null || itemDto.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderDetailsException("Unit price must be greater than 0 for product: " + itemDto.getProductId());
        }
        
        // TODO: Add inventory validation here
        // checkProductAvailability(itemDto.getProductId(), itemDto.getQuantity());
    }
    
    private void generateAndSetPaymentLink(OrderSummary order, CreateOrderResDto createOrderResDto) {
        try {

            PaymentOrderDetailsReqDto paymentOrderDetailsReqDto = new PaymentOrderDetailsReqDto();

            paymentOrderDetailsReqDto.setId(order.getId());
            paymentOrderDetailsReqDto.setOrderNumber(order.getOrderNumber());
            paymentOrderDetailsReqDto.setUserId(order.getUserId());
            paymentOrderDetailsReqDto.setOrderDate(order.getCreatedAt());
            paymentOrderDetailsReqDto.setPaymentStatus(order.getPaymentStatus());
            paymentOrderDetailsReqDto.setDiscount(order.getTotalDiscount());
            paymentOrderDetailsReqDto.setShippingCost(order.getTotalShippingCost());
            paymentOrderDetailsReqDto.setTotal(order.getTotalAmountToPay());
            paymentOrderDetailsReqDto.setCurrency(order.getCurrency());
            paymentOrderDetailsReqDto.setEmail(order.getEmail());
            paymentOrderDetailsReqDto.setPhone(order.getPhone());
            paymentOrderDetailsReqDto.setItems(order.getOrderItems().stream().map(item -> {
                PaymentOrderDetailsReqDto.OrderItemReqDto itemDto = new PaymentOrderDetailsReqDto.OrderItemReqDto();
                itemDto.setProductId(item.getProductId());
                itemDto.setProductName(item.getProductName());
                itemDto.setProductSku(item.getProductSku());
                itemDto.setProductImageUrl(item.getProductImageUrl());
                itemDto.setQuantity(item.getQuantity());
                itemDto.setUnitPrice(item.getUnitPrice());
                itemDto.setDiscount(item.getDiscountAmount());
                itemDto.setTax(item.getTaxAmount());
                itemDto.setTotalPrice(item.getTotalPrice());
                itemDto.setReturnWindowDays(order.getDeliveryAttempts());
                return itemDto;
            }).collect(Collectors.toList()));

            InitiatePaymentReqDto paymentRequest = new InitiatePaymentReqDto();
            paymentRequest.setOrderId(order.getId());
            paymentRequest.setPhone(order.getPhone());
            paymentRequest.setPaymentOrderDetailsReqDto(paymentOrderDetailsReqDto);

            String paymentUrl = ApplicationConfig.PAYMENT_SERVICE_URL;
            InitiatePaymentResDto paymentResponse = restTemplate.postForObject(
//                "http://" + paymentUrl + "/initiate",
                    "http://payment-service/payment/initiate",
                paymentRequest,
                InitiatePaymentResDto.class
            );
            
            if (paymentResponse != null && paymentResponse.getPaymentLink() != null) {
                createOrderResDto.setPaymentLink(paymentResponse.getPaymentLink());
                log.info("Generated payment link for order: {}", order.getOrderNumber());
            } else {
                log.warn("Failed to generate payment link for order: {}", order.getOrderNumber());
            }
            
        } catch (Exception e) {
            log.error("Error generating payment link for order {}: {}", order.getOrderNumber(), e.getMessage(), e);
            // Don't fail the order creation if payment link generation fails
            // The customer can still pay later
        }

    }

    @Override
    @Transactional(readOnly = true)
    public OrderResDto getOrderById(Long orderId) {
        log.info("Fetching order with ID: {}", orderId);
        
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));
                
        log.debug("Found order with ID: {}", orderId);
        return orderMapper.mapToOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResDto updateOrderStatus(Long orderId, OrderStatus newStatus) throws InvalidOrderDetailsException {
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
    
    private void updateOrderItemsStatus(Long orderId, OrderStatus newStatus) throws InvalidOrderDetailsException {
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
    
    private OrderItemStatus mapToItemStatus(OrderStatus orderStatus) throws InvalidOrderDetailsException {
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
    public OrderResDto cancelOrder(Long orderId) throws InvalidOrderDetailsException {
        log.info("Processing cancellation for order ID: {}", orderId);
        
        // 1. Fetch the order with its items
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));
        
        // 2. Validate if order can be canceled
        validateOrderCanBeCancelled(order);

        RefundReqDto refundReqDto = new RefundReqDto();
        refundReqDto.setPaymentId(order.getPaymentId());
        refundReqDto.setAmount(order.getTotalOrderAmount());
        refundReqDto.setOrderId(orderId);

        RefundResDto refundResDto = restTemplate.postForObject (ApplicationConfig.PAYMENT_SERVICE_URL + "/refund", refundReqDto,
                 RefundResDto.class);
        // 3. Update order status to CANCELLED
        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        assert refundResDto != null;
        order.setRefundId(refundResDto.getRefundId());
        order.setRefundTransactionId(refundResDto.getRefundTransactionId());
        order.setRefundDate(refundResDto.getRefundDate());
        order.setRefundAmount(refundResDto.getRefundAmount());

        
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
        // Publish ORDER_ITEM_CANCELLED_REFUNDED event
        OrderEvent event = new OrderEvent();
        event.setEventType(OrderEventType.ORDER_ITEM_CANCELLED_REFUNDED);
        event.setOrderId(cancelledOrder.getId() != null ? cancelledOrder.getId().toString() : null);
        event.setUserId(cancelledOrder.getUserId());
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("orderNumber", cancelledOrder.getOrderNumber());
        event.setOrderDetails(orderDetails);
        Map<String, Object> refundDetails = new HashMap<>();
        refundDetails.put("refundId", cancelledOrder.getRefundId());
        refundDetails.put("refundAmount", cancelledOrder.getRefundAmount());
        event.setRefundDetails(refundDetails);
        eventPublisher.publishOrderEvent(event);

        return orderMapper.mapToOrderResponse(cancelledOrder);
    }
    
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
    public OrderResDto processPayment(Long orderId) throws InvalidOrderDetailsException {
        return null;
    }

    @Override
    @Transactional
//    @PreAuthorize("hasRole('DELIVERY_PARTNER') or hasRole('WAREHOUSE_STAFF') or hasRole('ADMIN')")
    public OrderResDto shipOrder(Long orderId, ShippingDetailsDto shippingDetails) throws InvalidOrderDetailsException {
        log.info("Processing shipment for order ID: {}", orderId);
        
        // 1. Validate input
        if (shippingDetails == null) {
            throw new IllegalArgumentException("Shipping details are required");
        }
        
        // 2. Fetch the order with its items
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));
        if (order.getOrderStatus() != OrderStatus.PAID && order.getOrderStatus() != OrderStatus.PROCESSING) {
            throw new InvalidOrderStateException(
                String.format("Order %d cannot be shipped. Current status: %s. Expected: PAID or PROCESSING",
                    orderId, order.getOrderStatus())
            );
        }
        
        // 4. Update order status and shipping details
        order.setOrderStatus(OrderStatus.SHIPPED);
        order.setUpdatedAt(LocalDateTime.now());
        
        // 5. Set shipping information
        order.setTrackingNumber(shippingDetails.getTrackingNumber());
        order.setCarrierName(shippingDetails.getCarrierName());
        order.setServiceType(shippingDetails.getServiceType());
        order.setEstimatedDeliveryDate(shippingDetails.getEstimatedDeliveryDate());
        order.setTrackingUrl(shippingDetails.getTrackingUrl());
        order.setShippingNotes(shippingDetails.getNotes());
        order.setShippedAt(LocalDateTime.now());
        
        // 6. Update all order items to SHIPPED status
        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        orderItems.forEach(item -> {
            item.setItemStatus(OrderItemStatus.SHIPPED);
            item.setUpdatedAt(LocalDateTime.now());
        });
        
        // 7. Save the changes
        OrderSummary shippedOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        
        log.info("Successfully shipped order ID: {} with tracking number: {}", 
                orderId, shippingDetails.getTrackingNumber());
                
        // 8. TODO: Send shipping confirmation email/notification to customer
        
        return orderMapper.mapToOrderResponse(shippedOrder);
    }

    @Override
    @Transactional
//    @PreAuthorize("hasRole('DELIVERY_PARTNER') or hasRole('ADMIN')")
    public OrderResDto deliverOrder(Long orderId, DeliveryDetailsDto deliveryDetails) throws InvalidOrderDetailsException {
        log.info("Processing delivery for order ID: {}", orderId);
        
        // 1. Validate input
        if (deliveryDetails == null) {
            throw new IllegalArgumentException("Delivery details are required");
        }
        
        // 2. Fetch the order with its items
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        // 3. Validate order status
        if (order.getOrderStatus() != OrderStatus.SHIPPED && order.getOrderStatus() != OrderStatus.OUT_FOR_DELIVERY) {
            throw new InvalidOrderStateException(
                String.format("Order %d cannot be delivered. Current status: %s. Expected: SHIPPED or OUT_FOR_DELIVERY",
                    orderId, order.getOrderStatus())
            );
        }
        
        // 4. Update order status and delivery details
        order.setOrderStatus(OrderStatus.DELIVERED);
        order.setUpdatedAt(LocalDateTime.now());
        
        // 5. Set delivery information
        order.setDeliveredAt(deliveryDetails.getDeliveredAt() != null ?
                deliveryDetails.getDeliveredAt() : LocalDateTime.now());
        order.setRecipientName(deliveryDetails.getRecipientName());
        order.setRecipientRelationship(deliveryDetails.getRecipientRelationship());
        order.setDeliveryNotes(deliveryDetails.getDeliveryNotes());
        order.setDeliveryProof(deliveryDetails.getDeliveryProof());
        order.setDeliveryPersonName(deliveryDetails.getDeliveryPersonName());
        order.setDeliveryPersonContact(deliveryDetails.getDeliveryPersonContact());
        order.setDeliveryAttempts(order.getDeliveryAttempts() != null ? 
            order.getDeliveryAttempts() + 1 : 1);
        order.setIsDelivered(true);
        
        // 6. Update all order items to DELIVERED status with proper status validation
        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        orderItems.forEach(item -> {
            OrderItemStatus currentStatus = item.getItemStatus();
            
            // Use the validator to check if the item can be delivered
            if (!OrderItemStatusValidator.canBeDelivered(currentStatus)) {
                if (currentStatus == OrderItemStatus.DELIVERED) {
                    log.warn("Item {} is already marked as DELIVERED. Skipping update.", item.getId());
                } else {
                    log.warn("Cannot mark item {} as DELIVERED. Current status: {}", 
                        item.getId(), currentStatus);
                }
                return;
            }
            
            // Only update status if it's in a valid pre-delivery state
            item.setItemStatus(OrderItemStatus.DELIVERED);
            item.setUpdatedAt(LocalDateTime.now());
            log.debug("Updated item {} status to DELIVERED", item.getId());
        });
        
        // 7. Save the changes
        OrderSummary deliveredOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        
        log.info("Successfully delivered order ID: {} to {} at {}", 
                orderId, 
                deliveryDetails.getRecipientName(),
                order.getDeliveredAt());
                
        // 8. TODO: Send delivery confirmation email/notification to customer
        // Publish ORDER_DELIVERED event
        OrderEvent event = new OrderEvent();
        event.setEventType(OrderEventType.ORDER_DELIVERED);
        event.setOrderId(deliveredOrder.getId() != null ? deliveredOrder.getId().toString() : null);
        event.setUserId(deliveredOrder.getUserId());
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("orderNumber", deliveredOrder.getOrderNumber());
        orderDetails.put("email", deliveredOrder.getEmail());
        orderDetails.put("phone", deliveredOrder.getPhone());
        orderDetails.put("userName", deliveredOrder.getUserName());
        event.setOrderDetails(orderDetails);
        eventPublisher.publishOrderEvent(event);


        
        return orderMapper.mapToOrderResponse(deliveredOrder);
    }
    
    @Override
    @Transactional
    public OrderResDto returnOrder(Long orderId) throws InvalidOrderDetailsException {
        log.info("Processing return for order ID: {}", orderId);

        // 1. Fetch the order with its items
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        // 2. Validate if the order can be returned
        validateStatusTransition(order.getOrderStatus(), OrderStatus.RETURNED);

        // 3. Check if the order is in a returnable state (e.g., DELIVERED)
        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new IllegalStateException("Order must be in DELIVERED status to be returned. Current status: "
                    + order.getOrderStatus());
        }

        // 4. Process refund for the returned order
        RefundReqDto refundReqDto = new RefundReqDto();
        refundReqDto.setPaymentId(order.getPaymentId());
        refundReqDto.setAmount(order.getTotalOrderAmount());
        refundReqDto.setOrderId(orderId);

        log.info("Initiating refund for order ID: {}", orderId);
        RefundResDto refundResDto = restTemplate.postForObject(
                ApplicationConfig.PAYMENT_SERVICE_URL + "/refund",
                refundReqDto,
                RefundResDto.class
        );

        // 5. Update order status to RETURNED and set refund details
        order.setOrderStatus(OrderStatus.RETURNED);
        order.setUpdatedAt(LocalDateTime.now());

        if (refundResDto != null) {
            order.setRefundId(refundResDto.getRefundId());
            order.setRefundTransactionId(refundResDto.getRefundTransactionId());
            order.setRefundDate(refundResDto.getRefundDate());
            order.setRefundAmount(refundResDto.getRefundAmount());
            log.info("Refund processed for order ID: {} with transaction ID: {}",
                    orderId, refundResDto.getRefundTransactionId());
        } else {
            log.error("Failed to process refund for order ID: {}", orderId);
            throw new IllegalStateException("Failed to process refund for order: " + orderId);
        }

        // 6. Update all order items to RETURNED status
        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        orderItems.forEach(item -> {
            item.setItemStatus(OrderItemStatus.RETURNED);
            item.setUpdatedAt(LocalDateTime.now());
        });

        // 7. Save the changes
        OrderSummary returnedOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);

        // Publish ORDER_ITEM_RETURNED_REFUNDED event
        OrderEvent event = new OrderEvent();
        event.setEventType(OrderEventType.ORDER_ITEM_RETURNED_REFUNDED);
        event.setOrderId(returnedOrder.getId() != null ? returnedOrder.getId().toString() : null);
        event.setUserId(returnedOrder.getUserId());
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("orderNumber", returnedOrder.getOrderNumber());
        event.setOrderDetails(orderDetails);
        Map<String, Object> refundDetails = new HashMap<>();
        refundDetails.put("refundId", returnedOrder.getRefundId());
        refundDetails.put("refundAmount", returnedOrder.getRefundAmount());
        event.setRefundDetails(refundDetails);
        eventPublisher.publishOrderEvent(event);

        return orderMapper.mapToOrderResponse(returnedOrder);
    }

    @Override
    @Transactional
    public OrderResDto replaceOrder(Long orderId, CreateOrderReqDto replacementOrderDto) throws InvalidOrderDetailsException {
        log.info("Processing replacement for order ID: {}", orderId);
        
        // 1. Validate input
        if (replacementOrderDto == null) {
            throw new IllegalArgumentException("Replacement order details are required");
        }
        
        // 2. Find the original order
        OrderSummary originalOrder = orderSummaryRepository.findById(orderId)
            .orElseThrow(() -> new InvalidOrderDetailsException("Original order not found with ID: " + orderId));
        
        // 3. Validate original order can be replaced
        if (originalOrder.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException(
                String.format("Cannot replace order in %s state. Order must be in DELIVERED state.", 
                originalOrder.getOrderStatus()));
        }
        
        // 4. Create a new replacement order
        OrderSummary replacementOrder = new OrderSummary();
        
        // Copy relevant details from original order
        replacementOrder.setUserId(originalOrder.getUserId());
        replacementOrder.setUserName(originalOrder.getUserName());
        replacementOrder.setEmail(originalOrder.getEmail());
        replacementOrder.setPhone(originalOrder.getPhone());
        replacementOrder.setBillingAddressId(originalOrder.getBillingAddressId());
        replacementOrder.setShippingAddress(originalOrder.getShippingAddress());
        replacementOrder.setShippingAddressId(originalOrder.getShippingAddressId());
        replacementOrder.setParentOrderId(orderId); // Reference to original order
        replacementOrder.setOrderStatus(OrderStatus.SUBMITTED);
        replacementOrder.setPaymentMethod(originalOrder.getPaymentMethod());
        replacementOrder.setNotes("Replacement for order #" + originalOrder.getOrderNumber());
        
        // 5. Create order items from the replacement DTO
        List<OrderItem> replacementItems = replacementOrderDto.getItems().stream()
            .map(itemDto -> {
                OrderItem item = new OrderItem();
                item.setProductId(itemDto.getProductId());
                item.setProductName(itemDto.getProductName());
                item.setProductSku(itemDto.getSku());
                item.setQuantity(itemDto.getQuantity());
                item.setUnitPrice(itemDto.getUnitPrice());
                item.setItemStatus(OrderItemStatus.ORDERED);
                item.setOrderSummary(replacementOrder);
                return item;
            })
            .collect(Collectors.toList());
        
        replacementOrder.setOrderItems(replacementItems);
        
        // 6. Calculate order totals
        orderCalculator.calculateOrderTotals(replacementOrder, replacementItems);
        
        // 7. Save the replacement order
        OrderSummary savedReplacementOrder = orderSummaryRepository.save(replacementOrder);
        
        // 8. Update original order status to indicate replacement is in progress
        originalOrder.setOrderStatus(OrderStatus.REPLACEMENT_IN_PROGRESS);
        orderSummaryRepository.save(originalOrder);
        
        log.info("Created replacement order ID: {} for original order ID: {}", 
            savedReplacementOrder.getId(), orderId);
            
        // 9. TODO: Send notification to customer about replacement order
        // 10. TODO: Initiate return process for the original items if needed
        
        return orderMapper.mapToOrderResponse(savedReplacementOrder);
    }

    @Override
    @Transactional
    public OrderResDto replaceOrderItemsOverride(Long orderId, ReplaceOrderItemsReqDto replaceDto)
            throws InvalidOrderDetailsException {

        log.info("Processing replacement override for order ID: {}", orderId);

        // 1. Find and validate the original order
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new InvalidOrderDetailsException("Order not found with ID: " + orderId));

        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException("Only delivered orders can have items replaced");
        }

        // 2. Get all items for this order
        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        Map<Long, OrderItem> orderItemsMap = orderItems.stream()
                .collect(Collectors.toMap(OrderItem::getId, item -> item));

        // 3. Find and validate requested items to replace
        List<Long> invalidItemIds = new ArrayList<>();
//        List<OrderItem> itemsForReplacement = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        for (OrderItemReqDto replacementItem : replaceDto.getOrderItemsToReplace()) {
            OrderItem orgItem = orderItemsMap.get(replacementItem.getReplaceItemId());
            if (orgItem != null) {
                orgItem.setItemStatus(OrderItemStatus.REPLACED);
                orgItem.setUpdatedAt(now);
                orgItem.setNotes("Replaced - " + replacementItem.getReplacementReason());
                orgItem.setReplacement(true);
                orgItem.setItemStatus(OrderItemStatus.REPLACEMENT_IN_PROGRESS);
                orgItem.setOrderSummary(order);
                orgItem.setReplacedItemId(orgItem.getId());
                orgItem.setReplacementSequence(orgItem.getReplacementSequence() + 1);
                orgItem.setReplacement(true);
                orgItem.setReplacementReason(replacementItem.getReplacementReason());
                orgItem.setNotes(String.format("Replacement #%d for item %d - %s",
                        orgItem.getReplacementSequence(),
                        orgItem.getId(),
                        orgItem.getReplacementReason()));
//                addReplacementItem(order, itemsForReplacement, orgItem);
            } else {
                invalidItemIds.add(replacementItem.getReplaceItemId());
            }
        }

        if (!invalidItemIds.isEmpty()) {
            throw new InvalidOrderDetailsException("The following items were not found in order " + orderId + ": " + invalidItemIds);
        }

        OrderSummary updatedOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);

        // 6. Log the replacement
        log.info("Replaced {} items in order {}. Added {} replacement items",
                orderItems.size(), orderId, replaceDto.getOrderItemsToReplace().size());

        // 7. TODO: Trigger replacement workflow
        // 8. TODO: Send notification to customer

        return orderMapper.mapToOrderResponse(updatedOrder);
    }

    @Transactional
    @Override
    public OrderResDto replaceOrderItemsWithNewOrder(Long orderId, ReplaceOrderItemsReqDto replaceDto)
            throws InvalidOrderDetailsException {

        log.info("Processing replacement for order ID: {}", orderId);

        // 1. Find and validate the original order
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new InvalidOrderDetailsException("Order not found with ID: " + orderId));

        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException("Only delivered orders can have items replaced");
        }

        // 2. Get all items for this order
        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        Map<Long, OrderItem> orderItemsMap = orderItems.stream()
                .collect(Collectors.toMap(OrderItem::getId, item -> item));

        // 3. Find and validate requested items to replace
        List<Long> invalidItemIds = new ArrayList<>();
        List<OrderItem> itemsForReplacement = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        for (OrderItemReqDto replacementItem : replaceDto.getOrderItemsToReplace()) {
            OrderItem orgItem = orderItemsMap.get(replacementItem.getReplaceItemId());
            if (orgItem != null) {
                orgItem.setItemStatus(OrderItemStatus.REPLACED);
                orgItem.setUpdatedAt(now);
                orgItem.setNotes("Replaced - " + replacementItem.getReplacementReason());
                addReplacementItem(order, itemsForReplacement, orgItem);
            } else {
                invalidItemIds.add(replacementItem.getReplaceItemId());
            }
        }

        if (!invalidItemIds.isEmpty()) {
            throw new InvalidOrderDetailsException("The following items were not found in order " + orderId + ": " + invalidItemIds);
        }

        // 4. Update order status and save
//        order.setOrderStatus(OrderStatus.REPLACEMENT_IN_PROGRESS);
        order.getOrderItems().addAll(itemsForReplacement);

        // 5. Recalculate order totals
        orderCalculator.calculateOrderTotals(order, order.getOrderItems());

        OrderSummary updatedOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        orderItemRepository.saveAll(itemsForReplacement);

        // 6. Log the replacement
        log.info("Replaced {} items in order {}. Added {} replacement items",
                itemsForReplacement.size(), orderId, itemsForReplacement.size());

        // 7. TODO: Trigger replacement workflow
        // 8. TODO: Send notification to customer

        return orderMapper.mapToOrderResponse(updatedOrder);
    }


    @Override
    @Transactional
    public OrderResDto replaceOrderItems(Long orderId, ReplaceOrderItemsReqDto replaceDto) 
        throws InvalidOrderDetailsException {
        
        log.info("Processing replacement for order ID: {}", orderId);
        
        // 1. Find and validate the original order
        OrderSummary order = orderSummaryRepository.findById(orderId)
            .orElseThrow(() -> new InvalidOrderDetailsException("Order not found with ID: " + orderId));
        
        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException("Only delivered orders can have items replaced");
        }

        // 2. Get all items for this order
        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        Map<Long, OrderItem> orderItemsMap = orderItems.stream()
            .collect(Collectors.toMap(OrderItem::getId, item -> item));
        
        // 3. Find and validate requested items to replace
        List<Long> invalidItemIds = new ArrayList<>();
        List<OrderItem> itemsForReplacement = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        for (OrderItemReqDto replacementItem : replaceDto.getOrderItemsToReplace()) {
            OrderItem orgItem = orderItemsMap.get(replacementItem.getReplaceItemId());
            if (orgItem != null) {
                orgItem.setItemStatus(OrderItemStatus.REPLACED);
                orgItem.setUpdatedAt(now);
                orgItem.setNotes("Replaced - " + replacementItem.getReplacementReason());
                addReplacementItem(order, itemsForReplacement, orgItem);
            } else {
                invalidItemIds.add(replacementItem.getReplaceItemId());
            }
        }
        
        if (!invalidItemIds.isEmpty()) {
            throw new InvalidOrderDetailsException("The following items were not found in order " + orderId + ": " + invalidItemIds);
        }

        // 4. Update order status and save
//        order.setOrderStatus(OrderStatus.REPLACEMENT_IN_PROGRESS);
        order.getOrderItems().addAll(itemsForReplacement);
        
        // 5. Recalculate order totals
        orderCalculator.calculateOrderTotals(order, order.getOrderItems());
        
        OrderSummary updatedOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        orderItemRepository.saveAll(itemsForReplacement);

        // 6. Log the replacement
        log.info("Replaced {} items in order {}. Added {} replacement items", 
            itemsForReplacement.size(), orderId, itemsForReplacement.size());
        
        // 7. TODO: Trigger replacement workflow
        // 8. TODO: Send notification to customer
        
        return orderMapper.mapToOrderResponse(updatedOrder);
    }

    private void addReplacementItem(OrderSummary order, List<OrderItem> itemsToReplace, OrderItem originalItem) {
        OrderItem item = new OrderItem();
        item.setProductId(originalItem.getProductId());
        item.setProductName(originalItem.getProductName());
        item.setProductSku(originalItem.getProductSku());
        item.setQuantity(originalItem.getQuantity());
        item.setUnitPrice(originalItem.getUnitPrice());
        item.setDiscountAmount(BigDecimal.ZERO);
        item.setTaxAmount(BigDecimal.ZERO);
        item.setTotalPrice(BigDecimal.ZERO);
        item.setReplacement(true);
        item.setItemStatus(OrderItemStatus.REPLACEMENT_IN_PROGRESS);
        item.setOrderSummary(order);
        item.setReplacedItemId(originalItem.getId());
        item.setReplacementSequence(originalItem.getReplacementSequence() + 1);
        item.setReplacement(true);
        item.setReplacementReason(originalItem.getReplacementReason());
        item.setNotes(String.format("Replacement #%d for item %d - %s",
                originalItem.getReplacementSequence(),
                originalItem.getId(),
                originalItem.getReplacementReason()));

        itemsToReplace.add(item);
//        return true;
    }

    @Override
    public List<OrderItem> getReplacementHistory(Long itemId) {
        return orderItemRepository.findReplacementsByItemId(itemId);
    }

    @Override
    public List<OrderItem> getOrderReplacements(Long orderId) {
        return orderItemRepository.findReplacementItemsByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResDto getOrderByNumber(String orderNumber) throws InvalidOrderDetailsException {
        log.info("Fetching order with number: {}", orderNumber);
        
        OrderSummary order = orderSummaryRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with number: " + orderNumber));
                
        log.debug("Found order with number: {}", orderNumber);
        return orderMapper.mapToOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResDto> getUserOrders(String userId, int page, int size) throws InvalidDetailsException {
        log.info("Fetching page {} of orders for user ID: {}, page size: {}", page, userId, size);
        
        if (page < 0) {
            throw new IllegalArgumentException("Page index must not be less than zero");
        }
        if (size < 1) {
            throw new IllegalArgumentException("Page size must not be less than one");
        }
        
        Page<OrderSummary> userOrdersPage = orderSummaryRepository.findByUserIdOrderByCreatedAtDesc(
            userId, 
            PageRequest.of(page, size, Sort.by("createdAt").descending())
        );
        
        log.debug("Found {} orders for user ID: {} (page {} of {})", 
                userOrdersPage.getNumberOfElements(), 
                userId, 
                userOrdersPage.getNumber() + 1, 
                userOrdersPage.getTotalPages());
        
        return userOrdersPage.map(orderMapper::mapToOrderResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<OrderResDto> getUserOrders(String userId) throws InvalidDetailsException {
        // This method now uses the default implementation in the interface
        return OrderService.super.getUserOrders(userId);
    }

    @Override
    public List<OrderResDto> getAllOrders() {
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> hasUserPurchasedProduct(String userId, String productId) throws InvalidDetailsException {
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
    public Map<String, Integer> hasUserPurchasedProducts(String userId, List<String> productIds) throws InvalidDetailsException {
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

    @Override
    public PaymentStatusResDto getPaymentStatus(Long orderId) throws InvalidOrderDetailsException {
        log.info("Fetching payment status for order ID: {}", orderId);

        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

//        if (order.getOrderStatus() == OrderStatus.PAID) {
//            return orderMapper.mapToOrderResponse(order);
//        }
        PaymentStatusResDto paymentStatusResDto = new PaymentStatusResDto();
        paymentStatusResDto.setOrderId(orderId);
        paymentStatusResDto.setPaymentId(order.getPaymentId());
        paymentStatusResDto.setPaymentStatus(order.getPaymentStatus());
        paymentStatusResDto.setPaymentDate(order.getPaymentStatusDate());
        return paymentStatusResDto;
    }

    @Override
    public void updatePaymentStatus(PaymentStatusReqDto paymentStatusReqDto) throws InvalidOrderDetailsException {
        if (paymentStatusReqDto == null || paymentStatusReqDto.getOrderId() == null) {
            throw new InvalidOrderDetailsException("Invalid payment status payload");
        }
        OrderSummary order = orderSummaryRepository.findById(paymentStatusReqDto.getOrderId())
                .orElseThrow(() -> new InvalidOrderDetailsException("Order not found with ID: " + paymentStatusReqDto.getOrderId()));

        // Set basic fields
        if (paymentStatusReqDto.getNewPaymentStatus() != null) {
            order.setPaymentStatus(paymentStatusReqDto.getNewPaymentStatus());
            order.setPaymentStatusDate(paymentStatusReqDto.getPaymentStatusUpdatedAt() != null ?
                    paymentStatusReqDto.getPaymentStatusUpdatedAt() : LocalDateTime.now());
        }
        if (paymentStatusReqDto.getPaymentMethod() != null) {
            order.setPaymentMethod(paymentStatusReqDto.getPaymentMethod());
        }
        if (paymentStatusReqDto.getCurrency() != null) {
            order.setCurrency(paymentStatusReqDto.getCurrency());
        }
        if (paymentStatusReqDto.getPaymentId() != null) {
            order.setPaymentId(paymentStatusReqDto.getPaymentId());
        }
        if (paymentStatusReqDto.getProviderTransactionId() != null) {
            order.setPaymentTransactionId(paymentStatusReqDto.getProviderTransactionId());
            order.setProviderTransactionId(paymentStatusReqDto.getProviderTransactionId());
        }
        if (paymentStatusReqDto.getPaymentProvider() != null) {
            order.setPaymentProvider(paymentStatusReqDto.getPaymentProvider());
        }
        if (paymentStatusReqDto.getReceiptUrl() != null) {
            order.setReceiptUrl(paymentStatusReqDto.getReceiptUrl());
        }
        if (paymentStatusReqDto.getAmountPaid() != null) {
            order.setAmountPaid(paymentStatusReqDto.getAmountPaid());
        }
        if (paymentStatusReqDto.getTotalRefundedAmount() != null) {
            // accumulate if already present
            BigDecimal prev = order.getTotalRefundedAmount() != null ? order.getTotalRefundedAmount() : BigDecimal.ZERO;
            order.setTotalRefundedAmount(prev.add(paymentStatusReqDto.getTotalRefundedAmount()));
        }

        // If captured, consider marking order as PAID
        if (order.getPaymentStatus() == PaymentStatus.CAPTURED) {
            order.setOrderStatus(OrderStatus.PAID);
        }
        // If refunded fully, you may want to mark as REFUNDED or leave orderStatus unchanged
        // Persist
        order.setUpdatedAt(LocalDateTime.now());
        orderSummaryRepository.save(order);

        OrderEvent event = new OrderEvent();
        event.setEventType(OrderEventType.PAYMENT_COMPLETED);
        event.setOrderId(order.getId() != null ? order.getId().toString() : null);
        event.setUserId(order.getUserId());
        Map<String, Object> orderDetails = new HashMap<>();
//TODO: Gift option and receive message in Gift Dto
        orderDetails.put("message", "Message to shown when Gift Option is selected...");
        orderDetails.put("Order No: ", order.getOrderNumber());
        orderDetails.put("Notes", order.getNotes());
        orderDetails.put("User", order.getUserName());
        orderDetails.put("Status", String.valueOf(order.getOrderStatus()));
        orderDetails.put("Total Amount", String.valueOf(order.getTotalOrderAmount()));
        orderDetails.put("Receipt URL", order.getReceiptUrl());

        // Avoid infinite recursion: only put simple item data
        List<Map<String, Object>> simpleItems = order.getOrderItems() == null ? List.of() : order.getOrderItems().stream()
                .map(item -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("productImageUrl", item.getProductImageUrl());
                    m.put("productId", item.getProductId());
                    m.put("productName", item.getProductName());
                    m.put("quantity", item.getQuantity());
                    m.put("unitPrice", item.getUnitPrice());
                    m.put("totalPrice", item.getTotalPrice());
                    return m;
                })
                .collect(Collectors.toList());
        orderDetails.put("Items", simpleItems);

        Map<String, Object> paymentDetails = new HashMap<>();
        paymentDetails.put("paymentId", order.getPaymentId());
        paymentDetails.put("amountPaid", order.getAmountPaid());
        paymentDetails.put("paymentStatus", order.getPaymentStatus());

        String message = orderDetails.containsKey("message") ? String.valueOf(orderDetails.get("message")) : "";
        Map<String, String> productDescriptions = new HashMap<>();

//TODO: Fetch product descriptions from Product Service
        productDescriptions.put("productId", "Product Description to be retrieved from Product Service....");
        String orderDetailsHtml = formatGiftOrderEmailHtml(message, order, paymentDetails, productDescriptions);
        event.setToEmail(order.getEmail());
        event.setCcEmails(Arrays.asList("", ""));
        event.setBody(orderDetailsHtml);
        event.setSubject("Order Confirmation...");
        event.setOrderDetails(orderDetails);
        event.setPaymentDetails(paymentDetails);
        eventPublisher.publishOrderEvent(event);

    }

    @Override
    public OrderAddress createDeliveryAddress(OrderAddress address) throws InvalidDetailsException {
        if (address == null) {
            throw new InvalidDetailsException("Address payload cannot be null");
        }
        if (address.getUserId() == null || address.getUserId() <= 0) {
            throw new InvalidDetailsException("Address must have a valid userId");
        }
        if (!StringUtils.hasText(address.getName())) {
            throw new InvalidDetailsException("Address name is required");
        }
        if (!StringUtils.hasText(address.getPhone())) {
            throw new InvalidDetailsException("Address phone is required");
        }
        if (!StringUtils.hasText(address.getLine1())) {
            throw new InvalidDetailsException("Address line1 is required");
        }
        // Country: normalize and validate alpha-2 to avoid JPA validation failures
        if (!StringUtils.hasText(address.getCountry())) {
            throw new InvalidDetailsException("Country code is required");
        }
//        String country = address.getCountry().trim().toUpperCase(Locale.ROOT);
//        address.setCountry(country);
//        if (country.length() != 2) {
//            throw new InvalidDetailsException("Country code must be 2 letters (ISO 3166-1 alpha-2)");
//        }

        // new row is created
        address.setId(null);

        OrderAddress saved = orderAddressRepository.save(address);
        log.info("Created delivery address id={} for userId={}", saved.getId(), saved.getUserId());
        return saved;
    }

    @Override
    public OrderAddress updateDeliveryAddress(Long addressId, OrderAddress address) throws InvalidDetailsException {
        if (addressId == null || addressId <= 0) {
            throw new InvalidDetailsException("Address id must be provided");
        }
        if (address == null) {
            throw new InvalidDetailsException("Address payload cannot be null");
        }
        // If payload carries id, it must match path id
        if (address.getId() != null && !addressId.equals(address.getId())) {
            throw new InvalidDetailsException("Path id and body id do not match");
        }
        if (address.getUserId() == null || address.getUserId() <= 0) {
            throw new InvalidDetailsException("Address must have a valid userId");
        }

        OrderAddress existing = orderAddressRepository
                .findByIdAndUserId(addressId, address.getUserId())
                .orElseThrow(() -> new InvalidDetailsException(
                        "Address not found for id " + addressId + " and userId " + address.getUserId()));

        // Selective updates (only non-null values)
        if (StringUtils.hasText(address.getName()) && !address.getName().equals(existing.getName())) {
            existing.setName(address.getName());
        }
        if (StringUtils.hasText(address.getPhone()) && !address.getPhone().equals(existing.getPhone())) {
            existing.setPhone(address.getPhone());
        }
        if (StringUtils.hasText(address.getLine1()) && !address.getLine1().equals(existing.getLine1())) {
            existing.setLine1(address.getLine1());
        }
        if (address.getLine2() != null && !equalsNullable(address.getLine2(), existing.getLine2())) {
            existing.setLine2(address.getLine2());
        }
        if (address.getLandmark() != null && !equalsNullable(address.getLandmark(), existing.getLandmark())) {
            existing.setLandmark(address.getLandmark());
        }

        OrderAddress saved = orderAddressRepository.save(existing);
        log.info("Updated delivery address id={} for userId={}", saved.getId(), saved.getUserId());
        return saved;
    }

    private boolean equalsNullable(Object a, Object b) {
        return (a == null && b == null) || (a != null && a.equals(b));
    }

    @Override
    public OrderAddress getLatestAddressByUserId(Long userId) throws InvalidDetailsException {
        return orderAddressRepository.findFirstByUserIdOrderByUpdatedAtDesc(userId)
//                .map(address -> {
//                    // Prefer existing mapper on DTO if present
//                    try {
//                        return AddressDto.fromEntity(address);
//                    } catch (Throwable ignored) {
//                        // Minimal manual mapping as fallback (adjust fields if your AddressDto differs)
//                        AddressDto dto = new AddressDto();
//                        dto.setId(address.getId());
//                        dto.setName(address.getName());
//                        dto.setPhone(address.getPhone());
//                        dto.setLine1(address.getLine1());
//                        dto.setLine2(address.getLine2());
//                        dto.setLandmark(address.getLandmark());
//                        // If OrderAddress holds refs/ids, set them here similarly
//                        return dto;
//                    }
//                })
                .orElse(null);
    }

    @Override
    public List<OrderAddress> getUserAddresses(Long userId) throws InvalidDetailsException {
        return orderAddressRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    public OrderItem createOrderItem(CreateOrderReqDto.OrderItemReqDto itemDto, OrderSummary order) {
        OrderItem item = new OrderItem();
        item.setOrderSummary(order);
        item.setProductId(itemDto.getProductId());
        item.setProductSku(itemDto.getSku());
        item.setProductName(itemDto.getProductName());
        item.setProductImageUrl(itemDto.getProductImageUrl());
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

        // Add the item to the order's items list to maintain the bidirectional relationship
        if (order.getOrderItems() == null) {
            order.setOrderItems(new ArrayList<>());
        }
        order.getOrderItems().add(item);

        return item;
    }


    private static String formatOrderItemForEmailHtml(Object item) {
        if (item instanceof OrderItem oi) {
            StringBuilder sb = new StringBuilder();
            sb.append(escapeHtml(oi.getProductName()))
                    .append(" (Qty: ").append(oi.getQuantity())
                    .append(", Price: ").append(oi.getTotalPrice()).append(")");
            if (oi.getProductImageUrl() != null && !oi.getProductImageUrl().isBlank()) {
                sb.append("<br><img src='")
                        .append(escapeHtml(oi.getProductImageUrl()))
                        .append("' alt='Product Image' style='max-width:150px;max-height:150px;'>");
            }
            return sb.toString();
        } else if (item instanceof Map<?,?> map) {
            Object name = getMapValue(map, "productName", getMapValue(map, "product_name", "Item"));
            Object qty = getMapValue(map, "quantity", "");
            Object price = getMapValue(map, "totalPrice", getMapValue(map, "total_price", ""));
            Object imgUrl = getMapValue(map, "productImageUrl", getMapValue(map, "product_image_url", null));
            StringBuilder sb = new StringBuilder();
            sb.append(escapeHtml(String.valueOf(name)))
                    .append(" (Qty: ").append(qty)
                    .append(", Price: ").append(price).append(")");
            if (imgUrl != null && !imgUrl.toString().isBlank()) {
                sb.append("<br><img src='")
                        .append(escapeHtml(imgUrl.toString()))
                        .append("' alt='Product Image' style='max-width:100px;max-height:100px;'>");
            }
            return sb.toString();
        } else {
            return escapeHtml(String.valueOf(item));
        }
    }

    public static String formatGiftOrderEmailHtml(String message, OrderSummary order, Map<String, Object> paymentDetails, Map<String, String> productDescriptions) {
        StringBuilder sb = new StringBuilder();
        // Message at the top, as raw HTML, larger font
        if (message != null && !message.isBlank()) {
            sb.append("<div style='font-size:1.6em;margin-bottom:18px;'>").append(message).append("</div>");
        }
        sb.append("<table border='1' cellpadding='7' cellspacing='0' style='border-collapse:collapse;font-size:1em;min-width:400px;'>");
        // Order #
        sb.append("<tr><td><b>Order #</b></td><td>").append(escapeHtml(order.getOrderNumber())).append("</td></tr>");
        // Items
        sb.append("<tr><td><b>Items</b></td><td>");
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            sb.append("<table border='0' cellpadding='3' cellspacing='0'>");
            for (OrderItem item : order.getOrderItems()) {
                sb.append("<tr><td style='padding-bottom:8px;'>");
                if (item.getProductImageUrl() != null && !item.getProductImageUrl().isBlank()) {
                    sb.append("<img src='").append(escapeHtml(item.getProductImageUrl())).append("' alt='Product Image' style='max-width:100px;max-height:100px;vertical-align:middle;margin-right:8px;'>");
                }
                sb.append("<span style='vertical-align:middle;'>")
                        .append(escapeHtml(item.getProductName()))
                        .append(" (Qty: ").append(item.getQuantity())
                        .append(", Price: ").append(item.getTotalPrice()).append(")</span>");
                sb.append("</td></tr>");
            }
            sb.append("</table>");
        } else {
            sb.append("None");
        }
        sb.append("</td></tr>");
        // Order Status
        sb.append("<tr><td><b>Order Status</b></td><td>").append(escapeHtml(String.valueOf(order.getOrderStatus()))).append("</td></tr>");
        // Total Amount
        sb.append("<tr><td><b>Total Amount</b></td><td>").append(escapeHtml(String.valueOf(order.getTotalOrderAmount()))).append("</td></tr>");
        // Receipt URL
        if (order.getReceiptUrl() != null && !order.getReceiptUrl().isBlank()) {
            sb.append("<tr><td><b>Receipt</b></td><td><a href='")
                    .append(escapeHtml(order.getReceiptUrl()))
                    .append("' target='_blank'>View Receipt</a></td></tr>");
        }
        // Payment details
        if (paymentDetails != null) {
            if (paymentDetails.get("amountPaid") != null) {
                sb.append("<tr><td><b>Amount Paid</b></td><td>")
                        .append(escapeHtml(String.valueOf(paymentDetails.get("amountPaid")))).append("</td></tr>");
            }
            if (paymentDetails.get("paymentId") != null) {
                sb.append("<tr><td><b>Payment Reference Id</b></td><td>")
                        .append(escapeHtml(String.valueOf(paymentDetails.get("paymentId")))).append("</td></tr>");
            }
        }
        sb.append("</table>");
        // Product Descriptions Section
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            sb.append("<div style='margin-top:24px;'><b>Product Specifications:</b></div>");
            for (OrderItem item : order.getOrderItems()) {
                String desc = (productDescriptions != null) ? productDescriptions.getOrDefault(item.getProductId(), "No description available.") : "No description available.";
                sb.append("<div style='margin-top:10px;'><span style='font-weight:bold;'>")
                        .append(escapeHtml(item.getProductName())).append(":</span><br>")
                        .append("<div style='margin-left:18px;font-size:1em;color:#333;'>")
                        .append(escapeHtml(desc).replace("\n", "<br>"))
                        .append("</div></div>");
            }
        }
        return sb.toString();
    }

    private static String formatOrderItemForEmail(Object item) {
        if (item instanceof OrderItem oi) {
            return String.format("- %s (Qty: %d, Price: %s)",
                    oi.getProductName(), oi.getQuantity(), oi.getTotalPrice());
        } else if (item instanceof Map<?,?> map) {
            Object name = getMapValue(map, "productName", getMapValue(map, "product_name", "Item"));
            Object qty = getMapValue(map, "quantity", "");
            Object price = getMapValue(map, "totalPrice", getMapValue(map, "total_price", ""));
            return String.format("- %s (Qty: %s, Price: %s)", name, qty, price);
        } else {
            return "- " + item;
        }
    }

    private static Object getMapValue(Map<?,?> map, String key, Object defaultValue) {
        if (map.containsKey(key)) {
            Object val = map.get(key);
            return val != null ? val : defaultValue;
        }
        return defaultValue;
    }

    //    Simple HTML escape for text
    private static String escapeHtml(Object text) {
        if (text == null) return "";
        return String.valueOf(text)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static String formatOrderDetailsForEmail(Map<String, Object> details) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : details.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (value instanceof List<?> list) {
                sb.append(key).append(":\n");
                for (Object item : list) {
                    sb.append(formatOrderItemForEmail(item)).append("\n");
                }
            } else {
                sb.append(key).append(": ").append(value != null ? value : "").append("\n");
            }
        }
        return sb.toString();
    }

    public static String formatOrderDetailsForEmailHtml(Map<String, Object> details) {
        StringBuilder sb = new StringBuilder();
        sb.append("<table border='1' cellpadding='5' cellspacing='0' style='border-collapse:collapse;'>");
        for (Map.Entry<String, Object> entry : details.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            sb.append("<tr><td><b>").append(escapeHtml(key)).append("</b></td><td>");
            if ("Receipt URL".equalsIgnoreCase(key) && value != null && !value.toString().isBlank()) {
                sb.append("<a href='")
                  .append(escapeHtml(value.toString()))
                  .append("' target='_blank'>View Receipt</a>");
            } else if (value instanceof List<?> list) {
                sb.append("<table border='0' cellpadding='3' cellspacing='0'>");
                for (Object item : list) {
                    sb.append("<tr><td>").append(formatOrderItemForEmailHtml(item)).append("</td></tr>");
                }
                sb.append("</table>");
            } else {
                sb.append(value != null ? escapeHtml(value.toString()) : "");
            }
            sb.append("</td></tr>");
        }
        sb.append("</table>");
        return sb.toString();
    }


    public static String formatOrderSummaryForEmail(OrderSummary order) {
        StringBuilder sb = new StringBuilder();
        sb.append("Order Number: ").append(order.getOrderNumber()).append("\n");
        sb.append("Order Status: ").append(order.getOrderStatus()).append("\n");
        sb.append("Order Date: ").append(order.getCreatedAt()).append("\n");
        sb.append("Customer: ").append(order.getUserName()).append("\n");
        sb.append("Email: ").append(order.getEmail()).append("\n");
        sb.append("Phone: ").append(order.getPhone()).append("\n");
        sb.append("Payment Status: ").append(order.getPaymentStatus()).append("\n");
        sb.append("Payment Method: ").append(order.getPaymentMethod()).append("\n");
        sb.append("Total Amount: ").append(order.getTotalOrderAmount()).append("\n");
        sb.append("Amount To Pay: ").append(order.getTotalAmountToPay()).append("\n");
        sb.append("Currency: ").append(order.getCurrency()).append("\n");
        if (order.getPaymentId() != null) sb.append("Payment ID: ").append(order.getPaymentId()).append("\n");
        if (order.getPaymentTransactionId() != null) sb.append("Payment Txn ID: ").append(order.getPaymentTransactionId()).append("\n");
        if (order.getReceiptUrl() != null) sb.append("Receipt: ").append(order.getReceiptUrl()).append("\n");
        sb.append("\nItems:\n");
        if (order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                sb.append(formatOrderItemForEmail(item)).append("\n");
            }
        }
        return sb.toString();
    }

    public static String formatOrderSummaryForEmailHtml(OrderSummary order) {
        StringBuilder sb = new StringBuilder();
        sb.append("<table border='1' cellpadding='5' cellspacing='0' style='border-collapse:collapse;'>");
        sb.append("<tr><td><b>Order Number</b></td><td>").append(escapeHtml(String.valueOf(order.getOrderNumber()))).append("</td></tr>");
        sb.append("<tr><td><b>Order Status</b></td><td>").append(escapeHtml(String.valueOf(order.getOrderStatus()))).append("</td></tr>");
        sb.append("<tr><td><b>Order Date</b></td><td>").append(escapeHtml(String.valueOf(order.getCreatedAt()))).append("</td></tr>");
        sb.append("<tr><td><b>Customer</b></td><td>").append(escapeHtml(String.valueOf(order.getUserName()))).append("</td></tr>");
        sb.append("<tr><td><b>Email</b></td><td>").append(escapeHtml(String.valueOf(order.getEmail()))).append("</td></tr>");
        sb.append("<tr><td><b>Phone</b></td><td>").append(escapeHtml(String.valueOf(order.getPhone()))).append("</td></tr>");
        sb.append("<tr><td><b>Payment Status</b></td><td>").append(escapeHtml(String.valueOf(order.getPaymentStatus()))).append("</td></tr>");
        sb.append("<tr><td><b>Payment Method</b></td><td>").append(escapeHtml(String.valueOf(order.getPaymentMethod()))).append("</td></tr>");
        sb.append("<tr><td><b>Total Amount</b></td><td>").append(escapeHtml(String.valueOf(order.getTotalOrderAmount()))).append("</td></tr>");
        sb.append("<tr><td><b>Amount To Pay</b></td><td>").append(escapeHtml(String.valueOf(order.getTotalAmountToPay()))).append("</td></tr>");
        sb.append("<tr><td><b>Currency</b></td><td>").append(escapeHtml(String.valueOf(order.getCurrency()))).append("</td></tr>");
        if (order.getPaymentId() != null) sb.append("<tr><td><b>Payment ID</b></td><td>").append(escapeHtml(order.getPaymentId())).append("</td></tr>");
        if (order.getPaymentTransactionId() != null) sb.append("<tr><td><b>Payment Txn ID</b></td><td>").append(escapeHtml(order.getPaymentTransactionId())).append("</td></tr>");
        if (order.getReceiptUrl() != null) sb.append("<tr><td><b>Receipt</b></td><td><a href='")
            .append(escapeHtml(order.getReceiptUrl())).append("'>View Receipt</a></td></tr>");
        sb.append("<tr><td><b>Items</b></td><td>");
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            sb.append("<table border='0' cellpadding='3' cellspacing='0'>");
            for (OrderItem item : order.getOrderItems()) {
                sb.append("<tr><td>").append(formatOrderItemForEmailHtml(item)).append("</td></tr>");
            }
            sb.append("</table>");
        } else {
            sb.append("None");
        }
        sb.append("</td></tr>");
        sb.append("</table>");
        return sb.toString();
    }


    private void setOrderAddresses(OrderSummary order, OrderAddress billingAddress, OrderAddress shippingAddress) {
        // Set billing address directly from DTO
        order.setBillingAddressId(billingAddress.getId());

        // Set shipping address - use billing address if they are the same
        order.setShippingAddress(billingAddress.equals(shippingAddress) ? billingAddress : shippingAddress);
    }

}
