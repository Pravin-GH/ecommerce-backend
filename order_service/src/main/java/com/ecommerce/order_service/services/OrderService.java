package com.ecommerce.order_service.services;

import com.ecommerce.order_service.dtos.CreateOrderReqDto;
import com.ecommerce.order_service.dtos.OrderResDto;
import com.ecommerce.order_service.exceptions.InvalidOrderDetailsException;
import com.ecommerce.order_service.models.OrderStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface OrderService {
    OrderResDto createOrder(CreateOrderReqDto createOrderReqDto) throws InvalidOrderDetailsException;
    OrderResDto getOrder(Long orderId);
    OrderResDto updateOrderStatus(Long orderId, OrderStatus status);
    OrderResDto cancelOrder(Long orderId);
    OrderResDto processPayment(Long orderId);
    OrderResDto shipOrder(Long orderId);
    OrderResDto deliverOrder(Long orderId);
    OrderResDto returnOrder(Long orderId);
    OrderResDto refundOrder(Long orderId);
    OrderResDto getOrderByNumber(String orderNumber);
    List<OrderResDto> getUserOrders(String userId);
    List<OrderResDto> getAllOrders();
    Map<String, Integer> hasUserPurchasedProduct(String userId, String productId);
    Map<String, Integer> hasUserPurchasedProducts(String userId, List<String> productIds);
}
