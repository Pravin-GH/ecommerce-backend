package com.ecommerce.order_service.services;

import com.ecommerce.order_service.dtos.*;
import com.ecommerce.order_service.exceptions.InvalidDetailsException;
import com.ecommerce.order_service.exceptions.InvalidOrderDetailsException;
import com.ecommerce.order_service.models.OrderAddress;
import com.ecommerce.order_service.models.OrderItem;
import com.ecommerce.order_service.models.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.ecommerce.order_service.dtos.ShippingDetailsDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public interface OrderService {
    CreateOrderResDto createOrder(CreateOrderReqDto createOrderReqDto) throws InvalidOrderDetailsException;
    OrderResDto getOrderById(Long orderId) throws InvalidOrderDetailsException;
    OrderResDto updateOrderStatus(Long orderId, OrderStatus status) throws InvalidOrderDetailsException;

    @Transactional
    OrderResDto returnOrderItems(Long orderId, OrderItemsReturnReqDto returnItemsReqDto) throws InvalidOrderDetailsException;

    OrderResDto cancelOrder(Long orderId) throws InvalidOrderDetailsException;
    OrderResDto processPayment(Long orderId) throws InvalidOrderDetailsException;
    OrderResDto shipOrder(Long orderId, ShippingDetailsDto shippingDetails) throws InvalidOrderDetailsException;
    OrderResDto deliverOrder(Long orderId, DeliveryDetailsDto deliveryDetails) throws InvalidOrderDetailsException;
    OrderResDto returnOrder(Long orderId) throws InvalidOrderDetailsException;

    @Transactional
    OrderResDto replaceOrderItemsOverride(Long orderId, OrderItemsReplaceReqDto replaceDto)
            throws InvalidOrderDetailsException;

    @Transactional
    OrderResDto replaceOrderItemsWithNewOrder(Long orderId, OrderItemsReplaceReqDto replaceDto)
            throws InvalidOrderDetailsException;

    OrderResDto replaceOrderItems(Long orderId, OrderItemsReplaceReqDto replaceDto) throws InvalidOrderDetailsException;
    OrderResDto replaceOrder(Long orderId, CreateOrderReqDto replacementOrderDto) throws InvalidOrderDetailsException;
    List<OrderItem> getReplacementHistory(Long itemId);
    List<OrderItem> getOrderReplacements(Long orderId);
    OrderResDto getOrderByNumber(String orderNumber) throws InvalidOrderDetailsException;
    Page<OrderResDto> getUserOrders(String userId, int page, int size) throws InvalidDetailsException;

    default List<OrderResDto> getUserOrders(String userId) throws InvalidDetailsException {
        return getUserOrders(userId, 0, 10).getContent();
    }
    
    List<OrderResDto> getAllOrders();
    Map<String, Integer> hasUserPurchasedProduct(String userId, String productId) throws InvalidDetailsException;
    Map<String, Integer> hasUserPurchasedProducts(String userId, List<String> productIds) throws InvalidDetailsException;

    PaymentStatusResDto getPaymentStatus(Long orderId) throws InvalidOrderDetailsException;

    OrderResDto cancelOrderItems(Long orderId, OrderItemsCancelReqDto cancelOrderItemsReqDto) throws InvalidOrderDetailsException;

    void updatePaymentStatus(PaymentStatusReqDto paymentStatusReqDto) throws InvalidOrderDetailsException;

    OrderAddress createDeliveryAddress(OrderAddress address) throws InvalidDetailsException;
    OrderAddress updateDeliveryAddress(Long addressId, OrderAddress address) throws InvalidDetailsException;

    OrderAddress getLatestAddressByUserId(Long userId) throws InvalidDetailsException;
    List<OrderAddress> getUserAddresses(Long userId) throws InvalidDetailsException;

    Set<String> getVisibleStatusesForRole(String role);
    Map<String, Set<String>> getStatusTransitionsForRole(String role);
}
