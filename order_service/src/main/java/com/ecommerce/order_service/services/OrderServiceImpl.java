package com.ecommerce.order_service.services;

import com.ecommerce.order_service.configs.ApplicationConfig;
import com.ecommerce.order_service.dtos.*;
import com.ecommerce.order_service.events.OrderEventPublisher;
import com.ecommerce.order_service.exceptions.InvalidDetailsException;
import com.ecommerce.order_service.exceptions.InvalidOrderDetailsException;
import com.ecommerce.order_service.exceptions.OrderNotFoundException;
import com.ecommerce.order_service.mappers.OrderMapper;
import com.ecommerce.order_service.models.OrderEvent;
import com.ecommerce.order_service.models.OrderEventType;
import com.ecommerce.order_service.models.*;
import com.ecommerce.order_service.repositories.OrderAddressRepository;
import com.ecommerce.order_service.repositories.OrderItemRepository;
import com.ecommerce.order_service.repositories.OrderSummaryRepository;
import com.ecommerce.order_service.utils.OrderCalculator;
import com.ecommerce.order_service.utils.OrderNumberGenerator;
import com.ecommerce.order_service.utils.OrderUtil;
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
import java.util.Map;
import java.util.Set;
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

/* ***************************************** DELIVERY/SHIPPING ADDRESS *********************************************************** */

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
        address.setLastUsedAt(LocalDateTime.now());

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
        if (address.getLine2() != null && !OrderUtil.equalsNullable(address.getLine2(), existing.getLine2())) {
            existing.setLine2(address.getLine2());
        }
        if (address.getLandmark() != null && !OrderUtil.equalsNullable(address.getLandmark(), existing.getLandmark())) {
            existing.setLandmark(address.getLandmark());
        }

        OrderAddress saved = orderAddressRepository.save(existing);
        log.info("Updated delivery address id={} for userId={}", saved.getId(), saved.getUserId());
        return saved;
    }

/* ***************************************** ORDER ACTIONS ************************************************************************ */

    @Override
    @Transactional
    public CreateOrderResDto createOrder(CreateOrderReqDto createOrderReqDto) throws InvalidOrderDetailsException {
        log.info("Creating new order for user: {}", createOrderReqDto != null ? createOrderReqDto.getUserId() : "unknown");
        
        OrderUtil.validateCreateOrderRequest(createOrderReqDto);
        
        try {
            OrderSummary order = new OrderSummary();
            order.setOrderNumber(OrderNumberGenerator.generateOrderNumber());
            order.setUserId(createOrderReqDto.getUserId());
            order.setOrderStatus(OrderStatus.PLACED);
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

//            setOrderAddresses(order, createOrderReqDto.getBillingAddress(), createOrderReqDto.getShippingAddress());
            OrderUtil.setOrderAddressesFromDto(order, createOrderReqDto.getBillingAddressId(),
                    createOrderReqDto.getShippingAddressId());

            List<OrderItem> orderItems = OrderUtil.createAndValidateOrderItems(createOrderReqDto.getItems(), order);
            
            orderCalculator.calculateOrderTotals(order, orderItems);
            
            LocalDateTime now = LocalDateTime.now();
            order.setCreatedAt(now);
            order.setUpdatedAt(now);
            
            OrderSummary savedOrder = orderSummaryRepository.save(order);
            orderItemRepository.saveAll(orderItems);
            Optional<OrderAddress> orderDeliveryAddressOptional =
                    orderAddressRepository.findById(createOrderReqDto.getShippingAddressId());
            OrderAddress orderDeliveryAddress;
            if(orderDeliveryAddressOptional.isPresent()) {
                orderDeliveryAddress = orderDeliveryAddressOptional.get();
                orderDeliveryAddress.setLastUsedAt(LocalDateTime.now());
                orderAddressRepository.save(orderDeliveryAddress);
            }

            log.info("Successfully created order with id: {} and number: {}", 
                    savedOrder.getId(), savedOrder.getOrderNumber());
            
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
    @Transactional
    public OrderResDto updateOrderStatus(Long orderId, OrderStatus newStatus) throws InvalidOrderDetailsException {
        log.info("Updating status for order ID: {} to {}", orderId, newStatus);

        // 1. Fetch the order
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        // Idempotency check: Only update if status is different
        if (order.getOrderStatus() == newStatus) {
            log.info("Order ID: {} already in status {}. Skipping update and event publishing.", orderId, newStatus);
            return orderMapper.mapToOrderResponse(order);
        }

        OrderUtil.validateStatusTransition(order.getOrderStatus(), newStatus);
        OrderStatus previousStatus = order.getOrderStatus();
        order.setOrderStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());
        List<OrderItem> updatedItem = updateOrderItemsStatus(orderId, newStatus);
        OrderSummary updatedOrder = orderSummaryRepository.save(order);

        log.info("Updated order ID: {} status from {} to {}",
                orderId, previousStatus, newStatus);

        if(newStatus == OrderStatus.DELIVERED || newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.OUT_FOR_DELIVERY)
        {
//Send notification to customer
            OrderEvent event = new OrderEvent();
            event.setEventType(OrderEventType.valueOf("ORDER_" +newStatus.toString()));
            event.setOrderId(updatedOrder.getId() != null ? updatedOrder.getId().toString() : null);
            event.setUserId(updatedOrder.getUserId());
            Map<String, Object> orderDetails = new HashMap<>();
            orderDetails.put("orderNumber", updatedOrder.getOrderNumber());
            event.setOrderDetails(orderDetails);
            Map<String, Object> refundDetails = new HashMap<>();
            String emailBodyHtml = OrderUtil.sendOrderStatusEmail(updatedOrder, updatedItem, newStatus.toString(),
                    refundDetails, updatedOrder.getEmail());
            event.setToEmail(order.getEmail());
            event.setSubject("Order # " + updatedOrder.getOrderNumber() + " Status: " + newStatus.toString());
            event.setBody(emailBodyHtml);
            eventPublisher.publishOrderEvent(event);
            }
        return orderMapper.mapToOrderResponse(updatedOrder);
    }

    private List<OrderItem> updateOrderItemsStatus(Long orderId, OrderStatus newStatus) throws InvalidOrderDetailsException {
        List<OrderItem> items = orderItemRepository.findByOrderSummaryId(orderId);
        if (items == null || items.isEmpty()) {
            log.warn("No order items found for order ID: {}", orderId);
            return List.of();
        }

        OrderItemStatus itemStatus = OrderUtil.mapToItemStatus(newStatus);
        if (itemStatus == null) {
            return List.of();
        }



        items.forEach(item -> {
            if(!item.getItemStatus().isTerminal()) {
                item.setItemStatus(itemStatus);
                item.setUpdatedAt(LocalDateTime.now());
            }
        });

        List<OrderItem> updatedItems = orderItemRepository.saveAll(items);
        return updatedItems;
    }

    @Override
    @Transactional
    public OrderResDto replaceOrder(Long orderId, CreateOrderReqDto replacementOrderDto) throws InvalidOrderDetailsException {
        log.info("Processing replacement for order ID: {}", orderId);

        if (replacementOrderDto == null) {
            throw new IllegalArgumentException("Replacement order details are required");
        }

        OrderSummary originalOrder = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new InvalidOrderDetailsException("Original order not found with ID: " + orderId));

        if (originalOrder.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException(
                    String.format("Cannot replace order in %s state. Order must be in DELIVERED state.",
                            originalOrder.getOrderStatus()));
        }

        OrderSummary replacementOrder = new OrderSummary();

        replacementOrder.setUserId(originalOrder.getUserId());
        replacementOrder.setUserName(originalOrder.getUserName());
        replacementOrder.setEmail(originalOrder.getEmail());
        replacementOrder.setPhone(originalOrder.getPhone());
        replacementOrder.setBillingAddressId(originalOrder.getBillingAddressId());
        replacementOrder.setShippingAddress(originalOrder.getShippingAddress());
        replacementOrder.setShippingAddressId(originalOrder.getShippingAddressId());
        replacementOrder.setParentOrderId(orderId); // Reference to original order
        replacementOrder.setOrderStatus(OrderStatus.PLACED);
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
                    item.setItemStatus(OrderItemStatus.PLACED);
                    item.setOrderSummary(replacementOrder);
                    return item;
                })
                .collect(Collectors.toList());

        replacementOrder.setOrderItems(replacementItems);

        orderCalculator.calculateOrderTotals(replacementOrder, replacementItems);

        OrderSummary savedReplacementOrder = orderSummaryRepository.save(replacementOrder);
        originalOrder.setOrderStatus(OrderStatus.REPLACED);
        orderSummaryRepository.save(originalOrder);
        log.info("Created replacement order ID: {} for original order ID: {}", savedReplacementOrder.getId(), orderId);

        String emailBodyHtml = OrderUtil.sendOrderStatusEmail(savedReplacementOrder, replacementItems, "REPLACED", null,
                savedReplacementOrder.getEmail());
        String subject = "Order Replacement Processed - Order #" + savedReplacementOrder.getOrderNumber();
        String toEmail = savedReplacementOrder.getEmail();

        OrderEvent event = new OrderEvent();
        event.setEventType(OrderEventType.ORDER_ITEM_REPLACED);
        event.setOrderId(savedReplacementOrder.getId() != null ? savedReplacementOrder.getId().toString() : null);
        event.setUserId(savedReplacementOrder.getUserId());
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("orderNumber", savedReplacementOrder.getOrderNumber());
        event.setOrderDetails(orderDetails);
        event.setToEmail(toEmail);
        event.setSubject(subject);
        event.setBody(emailBodyHtml);
        eventPublisher.publishOrderEvent(event);

        return orderMapper.mapToOrderResponse(savedReplacementOrder);
    }

    @Override
    @Transactional
    public OrderResDto replaceOrderItemsOverride(Long orderId, OrderItemsReplaceReqDto replaceDto)
            throws InvalidOrderDetailsException {

        log.info("Processing replacement override for order ID: {}", orderId);

        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new InvalidOrderDetailsException("Order not found with ID: " + orderId));

        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException("Only delivered orders can have items replaced");
        }

        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        Map<Long, OrderItem> orderItemsMap = orderItems.stream()
                .collect(Collectors.toMap(OrderItem::getId, item -> item));

        List<Long> invalidItemIds = new ArrayList<>();
//        List<OrderItem> itemsForReplacement = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        for (OrderItemReqDto replacementItem : replaceDto.getOrderItemsToReplace()) {
            OrderItem orgItem = orderItemsMap.get(replacementItem.getReplaceItemId());
            if (orgItem != null && !orgItem.getItemStatus().isTerminal()) {
                orgItem.setItemStatus(OrderItemStatus.REPLACED);
                orgItem.setUpdatedAt(now);
                orgItem.setNotes("Replaced - " + replacementItem.getReplacementReason());
                orgItem.setReplacement(true);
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
            } else if(orgItem == null){
                invalidItemIds.add(replacementItem.getReplaceItemId());
            }
        }

        if (!invalidItemIds.isEmpty()) {
            throw new InvalidOrderDetailsException("The following items were not found in order " + orderId + ": " + invalidItemIds);
        }

        OrderSummary updatedOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);

        log.info("Replaced {} items in order {}. Added {} replacement items",
                orderItems.size(), orderId, replaceDto.getOrderItemsToReplace().size());

        // Send replacement email (no refund details)
//Send notification to customer
        OrderEvent event = new OrderEvent();
        event.setEventType(OrderEventType.ORDER_ITEM_REPLACED);
        event.setOrderId(updatedOrder.getId() != null ? updatedOrder.getId().toString() : null);
        event.setUserId(updatedOrder.getUserId());
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("orderNumber", updatedOrder.getOrderNumber());
        event.setOrderDetails(orderDetails);
        Map<String, Object> refundDetails = new HashMap<>();
        String emailBodyHtml = OrderUtil.sendOrderStatusEmail(updatedOrder, orderItems, "REPLACED", refundDetails,
                updatedOrder.getEmail());
        event.setToEmail(order.getEmail());
        event.setSubject("Order # " + updatedOrder.getOrderNumber() + ": Replacement Details");
        event.setBody(emailBodyHtml);
        eventPublisher.publishOrderEvent(event);

//        OrderUtil.sendOrderStatusEmail(updatedOrder, orderItems, "REPLACED", null, updatedOrder.getEmail());

        return orderMapper.mapToOrderResponse(updatedOrder);
    }

    @Transactional
    @Override
    public OrderResDto replaceOrderItemsWithNewOrder(Long orderId, OrderItemsReplaceReqDto replaceDto)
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
    public OrderResDto replaceOrderItems(Long orderId, OrderItemsReplaceReqDto replaceDto)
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
            if (orgItem != null && !orgItem.getItemStatus().isTerminal()) {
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

        orderCalculator.calculateOrderTotals(order, order.getOrderItems());

        OrderSummary updatedOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        orderItemRepository.saveAll(itemsForReplacement);

        log.info("Replaced {} items in order {}. Added {} replacement items",
                itemsForReplacement.size(), orderId, itemsForReplacement.size());

//TODO: Trigger replacement workflow - create new order for replacements

//Send notification to customer
        OrderEvent event = new OrderEvent();
        event.setEventType(OrderEventType.ORDER_ITEM_REPLACED);
        event.setOrderId(updatedOrder.getId() != null ? updatedOrder.getId().toString() : null);
        event.setUserId(updatedOrder.getUserId());
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("orderNumber", updatedOrder.getOrderNumber());
        event.setOrderDetails(orderDetails);
        Map<String, Object> refundDetails = new HashMap<>();
        String emailBodyHtml = OrderUtil.sendOrderStatusEmail(updatedOrder, itemsForReplacement, "REPLACED", refundDetails,
                updatedOrder.getEmail());
        event.setToEmail(order.getEmail());
        event.setSubject("Order # " + updatedOrder.getOrderNumber() + ": Replacement Details");
        event.setBody(emailBodyHtml);
        eventPublisher.publishOrderEvent(event);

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
    @Transactional
    public OrderResDto returnOrder(Long orderId) throws InvalidOrderDetailsException {
        log.info("Processing return for order ID: {}", orderId);

        // 1. Fetch the order with its items
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        // 2. Validate if the order can be returned
        OrderUtil.validateStatusTransition(order.getOrderStatus(), OrderStatus.RETURNED);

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
            item.setRefundAmount(refundResDto.getRefundAmount());
            item.setRefundId(refundResDto.getRefundId());
            item.setRefundDate(refundResDto.getRefundDate());
            item.setRefundTransactionId(refundResDto.getRefundTransactionId());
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
        String emailBodyHtml = OrderUtil.sendOrderStatusEmail(returnedOrder, orderItems, "RETURNED", refundDetails,
                returnedOrder.getEmail());
        event.setToEmail(order.getEmail());
        event.setSubject("Order Return & Refund Details");
        event.setBody(emailBodyHtml);
        eventPublisher.publishOrderEvent(event);

        return orderMapper.mapToOrderResponse(returnedOrder);
    }

    @Transactional
    @Override
    public OrderResDto returnOrderItems(Long orderId, OrderItemsReturnReqDto returnItemsReqDto) throws InvalidOrderDetailsException {
        log.info("Processing return for order ID: {}, items = {}", orderId,
                returnItemsReqDto.getOrderItemsToReturn().size());

        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        OrderUtil.validateStatusTransition(order.getOrderStatus(), OrderStatus.RETURNED);

        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new IllegalStateException("Order must be in DELIVERED status to be returned. Current status: "
                    + order.getOrderStatus());
        }


//        order.setOrderStatus(OrderStatus.RETURNED);
        order.setUpdatedAt(LocalDateTime.now());
        List<String> returnProductsIds = returnItemsReqDto.getOrderItemsToReturn().stream()
                                                        .map(OrderItemReqDto::getProductId)
                                                        .toList();
        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        BigDecimal refundAmount = orderItems.stream()
//                .map(OrderItem::getUnitPrice)
                .map(item -> returnProductsIds.contains(item.getProductId()) && item.getUnitPrice() != null && item.getQuantity() != null
                        ? item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                        : BigDecimal.ZERO)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Refund Amount: Return Items = " + refundAmount);

        RefundReqDto refundReqDto = new RefundReqDto();
        refundReqDto.setPaymentId(order.getPaymentId());
        refundReqDto.setAmount(refundAmount);
        refundReqDto.setOrderId(orderId);

        log.info("Initiating refund for order ID: {}", orderId);
        RefundResDto refundResDto = restTemplate.postForObject(
                ApplicationConfig.PAYMENT_SERVICE_URL + "/refund", refundReqDto, RefundResDto.class);

        if (refundResDto != null) {
            order.setRefundId(refundResDto.getRefundId());
            order.setRefundTransactionId(refundResDto.getRefundTransactionId());
            order.setRefundDate(refundResDto.getRefundDate());
//            order.setRefundAmount(order.getRefundAmount() != null ?
//                    order.getRefundAmount().add(refundResDto.getRefundAmount())
//                    : refundResDto.getRefundAmount());
            order.setRefundAmount(refundResDto.getRefundAmount());
            order.setRefundTransactionId(refundResDto.getRefundTransactionId());
            log.info("Refund processed for order ID: {} with transaction ID: {}",
                    orderId, refundResDto.getRefundTransactionId());
        } else {
            log.error("Failed to process refund for order ID: {}", orderId);
            throw new IllegalStateException("Failed to process refund for order: " + orderId);
        }

        List<OrderItem> itemsToReturn = new ArrayList<>();
        orderItems.forEach(item -> {
            if(!returnProductsIds.contains(item.getProductId())) {
                return;
            }
            item.setItemStatus(OrderItemStatus.RETURNED);
            item.setUpdatedAt(LocalDateTime.now());
            item.setRefundAmount(refundResDto.getRefundAmount());
            item.setRefundId(refundResDto.getRefundId());
            item.setRefundDate(refundResDto.getRefundDate());
            item.setRefundTransactionId(refundResDto.getRefundTransactionId());
            itemsToReturn.add(item);
        });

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
        String emailBodyHtml = OrderUtil.sendOrderStatusEmail(returnedOrder, itemsToReturn, "RETURNED", refundDetails,
                returnedOrder.getEmail());
        event.setToEmail(order.getEmail());
        event.setSubject("Order # " + returnedOrder.getOrderNumber() + " Return & Refund Details");
        event.setBody(emailBodyHtml);
        eventPublisher.publishOrderEvent(event);

        return orderMapper.mapToOrderResponse(returnedOrder);
    }


    @Override
    @Transactional
    public OrderResDto cancelOrder(Long orderId) throws InvalidOrderDetailsException {
        log.info("Processing cancellation for order ID: {}", orderId);

        // 1. Fetch the order with its items
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        // 2. Validate if order can be canceled
        OrderUtil.validateOrderCanBeCancelled(order);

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
        String emailBodyHtml = OrderUtil.sendOrderStatusEmail(cancelledOrder, orderItems, "CANCELLED", refundDetails,
                cancelledOrder.getEmail());
        event.setToEmail(order.getEmail());
        event.setSubject("Order Cancellation & Refund Details");
        event.setBody(emailBodyHtml);
        eventPublisher.publishOrderEvent(event);

        return orderMapper.mapToOrderResponse(cancelledOrder);
    }

    @Override
    public OrderResDto cancelOrderItems(Long orderId, OrderItemsCancelReqDto cancelOrderItemsReqDto) throws InvalidOrderDetailsException {
        log.info("Processing cancellation for order ID: {}", orderId);

        // 1. Fetch the order with its items
        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        // 2. Validate if order can be canceled
        OrderUtil.validateOrderCanBeCancelled(order);

        // Extract product IDs from the request DTO
        List<String> productsToCancel = cancelOrderItemsReqDto.getOrderItemsToCancel().stream()
                .map(OrderItemReqDto::getProductId)
                .toList();
        List<OrderItem> orderItems = orderItemRepository.findByOrderSummaryId(orderId);
        List<OrderItem> cancelledItems = new ArrayList<>();
        for (OrderItem item : orderItems) {
            if (productsToCancel.contains(item.getProductId())) {
                item.setItemStatus(OrderItemStatus.CANCELLED);
                item.setUpdatedAt(LocalDateTime.now());
                cancelledItems.add(item);
            }
        }

        // Calculate refund for only cancelled items
        BigDecimal refundAmount = cancelledItems.stream()
//                .map(OrderItem::getUnitPrice)
                .map(item -> item.getUnitPrice() != null && item.getQuantity() != null
                        ? item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                        : BigDecimal.ZERO)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Refund Amount: Cancel Items = " + refundAmount);
        // If no items were cancelled or refund amount is zero, do not call payment service
        if (cancelledItems.isEmpty() || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("No items cancelled or refund amount is zero. Skipping refund request to payment service.");
            OrderSummary cancelledOrder = orderSummaryRepository.save(order);
            return orderMapper.mapToOrderResponse(cancelledOrder);
        }

        RefundReqDto refundReqDto = new RefundReqDto();
        refundReqDto.setPaymentId(order.getPaymentId());
        refundReqDto.setAmount(refundAmount);
        refundReqDto.setOrderId(orderId);

        log.info("Refund request for order {}, paymentId: {}, refundAmount: {}", orderId, order.getPaymentId(), refundAmount);

        RefundResDto refundResDto = restTemplate.postForObject(
                ApplicationConfig.PAYMENT_SERVICE_URL + "/refund", refundReqDto,
                RefundResDto.class);

        order.setUpdatedAt(LocalDateTime.now());
        assert refundResDto != null;
        order.setRefundId(refundResDto.getRefundId());
        order.setRefundTransactionId(refundResDto.getRefundTransactionId());
        order.setRefundDate(refundResDto.getRefundDate());
        order.setRefundAmount(refundResDto.getRefundAmount());

        OrderSummary cancelledOrder = orderSummaryRepository.save(order);
        orderItemRepository.saveAll(cancelledItems);

        log.info("Successfully cancelled items of order ID: {}", orderId);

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

        // Only send cancelled items in email/event
        String emailBodyHtml = OrderUtil.sendOrderStatusEmail(cancelledOrder, cancelledItems, "CANCELLED", refundDetails,
                cancelledOrder.getEmail());
        event.setToEmail(order.getEmail());
        event.setSubject("Order # " + cancelledOrder.getOrderNumber() + ": Item(s) Cancellation & Refund Details");
        event.setBody(emailBodyHtml);
        eventPublisher.publishOrderEvent(event);

        return orderMapper.mapToOrderResponse(cancelledOrder);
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

        // --- New: Log and process individual refund details if present ---
        if (paymentStatusReqDto.getRefunds() != null && !paymentStatusReqDto.getRefunds().isEmpty()) {
            log.info("Received {} refund(s) for order {}: {}", paymentStatusReqDto.getRefunds().size(), order.getId(), paymentStatusReqDto.getRefunds());
            // You can process/store these details as needed for your business logic
            // For now, just log them for visibility
        }

        // --- New: Prevent confirmation for cancelled/terminal orders ---
        if (order.getOrderStatus() == OrderStatus.CANCELLED ||
            order.getOrderStatus() == OrderStatus.RETURNED ||
            order.getOrderStatus() == OrderStatus.REPLACED) {
            // Just update payment info, do not change order status or send confirmation email
            order.setUpdatedAt(LocalDateTime.now());
            orderSummaryRepository.save(order);
            return;
        }

        // If captured, consider marking order as CONFIRMED
        if (order.getPaymentStatus() == PaymentStatus.CAPTURED) {
            order.setOrderStatus(OrderStatus.CONFIRMED);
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
        String orderDetailsHtml = OrderUtil.formatGiftOrderEmailHtml(message, order, paymentDetails,
                productDescriptions);
        event.setToEmail(order.getEmail());
        event.setCcEmails(Arrays.asList("", ""));
        event.setBody(orderDetailsHtml);
        event.setSubject("Order Confirmation...");
        event.setOrderDetails(orderDetails);
        event.setPaymentDetails(paymentDetails);
        eventPublisher.publishOrderEvent(event);

    }

    @Override
    public OrderResDto processPayment(Long orderId) throws InvalidOrderDetailsException {
        return null;
    }

/* ***************************************** DELIVERY STATUS UPDATES ************************************************************************* */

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
        if (order.getOrderStatus() != OrderStatus.CONFIRMED && order.getOrderStatus() != OrderStatus.PROCESSING) {
            throw new InvalidOrderStateException(
                    String.format("Order %d cannot be shipped. Current status: %s. Expected: CONFIRMED or PROCESSING",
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

/* **************************************** ORDER, PAYMENT, ADDRESS DETAILS/QUERIES ************************************************************ */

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
    public OrderResDto getOrderById(Long orderId) {
        log.info("Fetching order with ID: {}", orderId);

        OrderSummary order = orderSummaryRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        log.debug("Found order with ID: {}", orderId);
        return orderMapper.mapToOrderResponse(order);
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

//        if (order.getOrderStatus() == OrderStatus.CONFIRMED) {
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
//        return orderAddressRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        return orderAddressRepository.findByUserIdOrderByLastUsedAtDesc(userId);
    }

    private void setOrderAddresses(OrderSummary order, OrderAddress billingAddress, OrderAddress shippingAddress) {
        // Set billing address directly from DTO
        order.setBillingAddressId(billingAddress.getId());

        // Set shipping address - use billing address if they are the same
        order.setShippingAddress(billingAddress.equals(shippingAddress) ? billingAddress : shippingAddress);
    }


    @Override
    public Set<String> getVisibleStatusesForRole(String role) {
        try {
            OrderStatus.UserRole userRole = OrderStatus.UserRole.valueOf(role.toUpperCase());
            return OrderStatus.getVisibleStatusesForRole(userRole)
                    .stream()
                    .map(Enum::name)
                    .collect(Collectors.toSet());
        } catch (IllegalArgumentException e) {
            return Set.of(); // or throw custom exception if preferred
        }
    }


    @Override
    public Map<String, Set<String>> getStatusTransitionsForRole(String role) {
        try {
            OrderStatus.UserRole userRole = OrderStatus.UserRole.valueOf(role.toUpperCase());
            Set<OrderStatus> visibleStatuses = OrderStatus.getVisibleStatusesForRole(userRole);
            return visibleStatuses.stream()
                    .collect(Collectors.toMap(
                            Enum::name,
                            status -> status.getNextValidStatusesForRole(userRole).stream().map(Enum::name).collect(Collectors.toSet())
                    ));
        } catch (IllegalArgumentException e) {
            return Map.of(); // or throw custom exception if preferred
        }
    }
}
