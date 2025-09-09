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
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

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

/*
    // Cache of ISO-3166 alpha-2 country codes for fast validation
    private static final Set<String> ISO2_COUNTRIES = new HashSet<>(Arrays.asList(Locale.getISOCountries()));

    // Normalize incoming country code to ISO-3166 alpha-2 (2 letters). Returns null if invalid.
    private String normalizeToIso2(String code) {
        if (!StringUtils.hasText(code)) return null;
        String c = code.trim().toUpperCase(Locale.ROOT);
        if (c.length() == 2) {
            return ISO2_COUNTRIES.contains(c) ? c : null;
        }
        if (c.length() == 3) {
            // Try map alpha-3 to alpha-2
            for (String iso2 : ISO2_COUNTRIES) {
                try {
                    Locale loc = new Locale("", iso2);
                    if (c.equalsIgnoreCase(loc.getISO3Country())) {
                        return iso2;
                    }
                } catch (MissingResourceException ignored) {
                }
            }
            return null;
        }
        return null;
    }
*/

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
//    @Operation(summary = "Create a new order",
//              description = "Creates a new order with the provided items")
//    @ApiResponse(responseCode = "201", description = "Order created successfully")
//    @ApiResponse(responseCode = "400", description = "Invalid order details")
    public CreateOrderResDto createOrder(@Valid @RequestBody CreateOrderReqDto createOrderReqDto) throws InvalidOrderDetailsException {
        log.info("Received request to create new order for user: {}", createOrderReqDto.getUserId());
        log.debug("Order details: {}", createOrderReqDto);
        Long billId = createOrderReqDto.getBillingAddressId();
        Long shipId = createOrderReqDto.getShippingAddressId();
        if (billId == null || billId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid billingAddress.id");
        }
        if (shipId == null || shipId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid shippingAddress.id");
        }

        // Pre-validate that both address IDs exist for this user to avoid FK violations
        final Long uid;
        try {
            uid = Long.valueOf(createOrderReqDto.getUserId());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid userId: " + createOrderReqDto.getUserId());
        }
        try {
            List<OrderAddress> userAddrs = orderService.getUserAddresses(uid);
            Set<Long> ownedAddrIds = new HashSet<>();
            if (userAddrs != null) {
                for (OrderAddress a : userAddrs) {
                    if (a != null && a.getId() != null) ownedAddrIds.add(a.getId());
                }
            }
//            if (!ownedAddrIds.contains(billId)) {
//                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
//                        "Billing address id " + billId + " not found for user " + uid);
//            }
            if (!ownedAddrIds.contains(shipId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Shipping address id " + shipId + " not found for user " + uid);
            }
        } catch (InvalidDetailsException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to validate user addresses: " + e.getMessage(), e);
        }

        log.info("Creating order for user {} with billingAddressId={} and shippingAddressId={}",
                createOrderReqDto.getUserId(), billId, shipId);

        // Delegate to service; service should link by id only (no address persist)
        return orderService.createOrder(createOrderReqDto);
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

    //no pagination
    @GetMapping("/user-np/{userId}")
    public List<OrderResDto> getUserOrders(
            @PathVariable @NotNull(message = "User ID is required") String userId) throws InvalidDetailsException {
        log.info("Received request to get all orders for user: {}", userId);
        return orderService.getUserOrders(userId);
    }

    @GetMapping("/userid/{userId}")
    public ResponseEntity<Page<OrderResDto>> getUserOrders(
            @PathVariable @NotNull(message = "User ID is required") String userId,
            @RequestParam(name="page", defaultValue="0") int page,
            @RequestParam(name="size", defaultValue="10") int size
            ) throws InvalidDetailsException {
        log.info("Received request to get all orders for user: {}, pageNo: {}, pageSize: {} ", userId, page, size);
        return ResponseEntity.ok(orderService.getUserOrders(userId, page, size));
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
//        return orderService.replaceOrderItems(orderId, replaceDto);
        return orderService.replaceOrderItemsOverride(orderId, replaceDto);
    }

    @PostMapping("/{orderId}/return-order")
    public OrderResDto returnOrder(@PathVariable Long orderId) {
        log.info("Received request to return entire order ID: {}", orderId);
        return orderService.returnOrder(orderId);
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

    @PostMapping({"/addr", "/addr/"})
    public AddressDto addUserAddress(@Valid @RequestBody AddressDto addressDto) throws InvalidDetailsException {
        log.info("Adding new address for user ID: {}", addressDto.getUserId());
        if (addressDto.getUserId() == null || addressDto.getUserId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid userId in address");
        }
        // Normalize and validate country code early
//        String normalizedCountry = normalizeToIso2(addressDto.getCountry());
//        if (normalizedCountry == null) {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
//                    "Invalid country code. Provide ISO 3166-1 alpha-2 (2 letters) or alpha-3 that can be mapped.");
//        }
//        addressDto.setCountry(normalizedCountry);

        // Convert to entity and force new insert
        OrderAddress addrEntity = AddressMapper.toEntity(addressDto);
        addrEntity.setId(null);

        OrderAddress savedAddr = orderService.createDeliveryAddress(addrEntity);
        return AddressMapper.toDto(savedAddr);
    }

    @PutMapping({"/addr/{addressId}", "/addr/{addressId}/"})
    public AddressDto updateUserAddress(@PathVariable Long addressId, @Valid @RequestBody AddressDto addressDto)
            throws InvalidDetailsException {
        log.info("Updating address id={} for userId={}", addressId, addressDto != null ? addressDto.getUserId() : null);

        if (addressId == null || addressId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid addressId");
        }
        if (addressDto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Address payload cannot be null");
        }
        if (addressDto.getUserId() == null || addressDto.getUserId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid userId in address");
        }
        if (addressDto.getId() != null && !addressId.equals(addressDto.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Path id and body id do not match");
        }

        // Normalize country if present in payload
//        if (StringUtils.hasText(addressDto.getCountry())) {
//            String normalizedCountry = normalizeToIso2(addressDto.getCountry());
//            if (normalizedCountry == null) {
//                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
//                        "Invalid country code. Provide ISO 3166-1 alpha-2 (2 letters) or alpha-3 that can be mapped.");
//            }
//            addressDto.setCountry(normalizedCountry);
//        }

        OrderAddress toUpdate = AddressMapper.toEntity(addressDto);
        toUpdate.setId(addressId); // ensure id is set for update

        OrderAddress updated = orderService.updateDeliveryAddress(addressId, toUpdate);
        return AddressMapper.toDto(updated);
    }
}
