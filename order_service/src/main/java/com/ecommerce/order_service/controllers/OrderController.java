package com.ecommerce.order_service.controllers;

import com.ecommerce.order_service.dtos.*;
import com.ecommerce.order_service.exceptions.InvalidDetailsException;
import com.ecommerce.order_service.exceptions.InvalidOrderDetailsException;
import com.ecommerce.order_service.exceptions.OrderNotFoundException;
import com.ecommerce.order_service.mappers.AddressMapper;
import com.ecommerce.order_service.models.OrderAddress;
import com.ecommerce.order_service.models.OrderItem;
import com.ecommerce.order_service.models.OrderStatus;
import com.ecommerce.order_service.services.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

//@Tag(name = "Order Management", description = "APIs for managing orders")
@Slf4j

@RestController
@RequestMapping({"/orders", "/orders/"})
@RequiredArgsConstructor
public class OrderController {

    OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
//    @Operation(summary = "Create a new order",
//              description = "Creates a new order with the provided items")
//    @ApiResponse(responseCode = "201", description = "Order created successfully")
//    @ApiResponse(responseCode = "400", description = "Invalid order details")
    public CreateOrderResDto createOrder(@Valid @RequestBody CreateOrderReqDto createOrderReqDto) throws InvalidOrderDetailsException {
        log.info("Received request to create new order for user: {}", createOrderReqDto.getUserId());
        log.debug("Order details: {}", createOrderReqDto);
        try {
            return orderService.createOrder(createOrderReqDto);
        } catch (InvalidOrderDetailsException e) {
            log.error("Failed to create order: {}", e.getMessage(), e);
            throw e;
        }
    }

    @PatchMapping("/{orderId}")
    public OrderResDto updateOrderStatus(
            @PathVariable @NotNull(message = "Order ID is required") Long orderId,
            @RequestParam @NotNull(message = "Status is required") OrderStatus status) {
        log.info("Received request to update order ID: {} status to: {}", orderId, status);
        return orderService.updateOrderStatus(orderId, status);
    }

    @DeleteMapping("/{orderId}")
//    @ResponseStatus(HttpStatus.OK)
//    @Operation(summary = "Cancel an order",
//              description = "Cancels an existing order if it's in a cancellable state")
//    @ApiResponse(responseCode = "200", description = "Order cancelled successfully")
//    @ApiResponse(responseCode = "400", description = "Order cannot be cancelled")
//    @ApiResponse(responseCode = "404", description = "Order not found")
    public OrderResDto cancelOrder(
            @PathVariable @NotNull(message = "Order ID is required") Long orderId) {
        log.info("Received request to cancel order ID: {}", orderId);
        return orderService.cancelOrder(orderId);
    }

    @GetMapping("/payment/{orderId}")
    public PaymentStatusResDto getPaymentStatus(@PathVariable Long orderId) {
        log.info("Received request to get payment status for order ID: {}", orderId);
        return orderService.getPaymentStatus(orderId);
    }

    @PostMapping("/payment")
    public void updatePaymentStatus(@RequestBody PaymentStatusReqDto paymentStatusReqDto) {
        log.info("Received request to update payment status for order ID: {}", paymentStatusReqDto.getOrderId());
        orderService.updatePaymentStatus(paymentStatusReqDto);
    }

    @GetMapping("/{orderId}")
    public OrderResDto getOrderById(
            @PathVariable @NotNull(message = "Order number is required") Long orderId) {
        log.info("Received request to get order by number: {}", orderId);

        return orderService.getOrderById(orderId);
    }

    @GetMapping("/no/{orderNumber}")
    public OrderResDto getOrderByNumber(
            @PathVariable @NotNull(message = "Order number is required") String orderNumber) {
        log.info("Received request to get order by number: {}", orderNumber);
        return orderService.getOrderByNumber(orderNumber);
    }

    @GetMapping("/userid/{userId}")
    public List<OrderResDto> getUserOrders(
            @PathVariable @NotNull(message = "User ID is required") String userId) throws InvalidDetailsException {
        log.info("Received request to get all orders for user: {}", userId);
        return orderService.getUserOrders(userId);
    }

    @GetMapping("/purchase/check")
    public Map<String, Integer> hasUserPurchasedProduct(
            @RequestParam @NotNull(message = "User ID is required") String userId,
            @RequestParam @NotNull(message = "Product ID is required") String productId) throws InvalidDetailsException {
        log.info("Checking if user {} has purchased product {}", userId, productId);
        return orderService.hasUserPurchasedProduct(userId, productId);
    }

    @GetMapping("/purchase/check-multiple")
    public Map<String, Integer> hasUserPurchasedProducts(
            @RequestParam @NotNull(message = "User ID is required") String userId,
            @RequestParam @NotNull(message = "Product IDs are required") List<String> productIds) throws InvalidDetailsException {
        log.info("Checking if user {} has purchased products: {}", userId, productIds);
        return orderService.hasUserPurchasedProducts(userId, productIds);
    }

    @PostMapping("/{orderId}/replace-items")
    @ResponseStatus(HttpStatus.OK)
    public OrderResDto replaceOrderItems(
            @PathVariable Long orderId,
            @Valid @RequestBody ReplaceOrderItemsReqDto replaceDto) {
        log.info("Received request to replace items for order ID: {}", orderId);
        return orderService.replaceOrderItems(orderId, replaceDto);
    }

    @GetMapping("/items/{itemId}/replacement-history")
    public List<OrderItem> getReplacementHistory(@PathVariable Long itemId) {
        log.info("Fetching replacement history for item ID: {}", itemId);
        return orderService.getReplacementHistory(itemId);
    }

    @GetMapping("/{orderId}/replacements")
    public List<OrderItem> getOrderReplacements(@PathVariable Long orderId) {
        log.info("Fetching all replacements for order ID: {}", orderId);
        return orderService.getOrderReplacements(orderId);
    }


    @GetMapping("/addr/{userId}")
    public List<AddressDto> getUserAddresses(@PathVariable Long userId) throws InvalidDetailsException {
        log.info("Fetching address for user ID: {}", userId);
//        final Long uid;
//        try {
//            uid = Long.valueOf(userId);
//        } catch (NumberFormatException ex) {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid userId: " + userId);
//        }
        List<OrderAddress> orderAddress = orderService.getUserAddresses(userId);
        if (orderAddress == null){
//            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No address found for user " + userId);
            return List.of();
        }
        return orderAddress.stream()
                .map(AddressMapper::toDto)
                .toList();
    }
}
