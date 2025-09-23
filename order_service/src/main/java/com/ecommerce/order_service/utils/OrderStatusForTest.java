package com.ecommerce.order_service.utils;

import com.ecommerce.order_service.models.OrderStatus;
import com.ecommerce.order_service.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

public class OrderStatusForTest {

    private OrderService orderService;
    private Map<String, String> nextFulfillmentStatusMap = Map.of(
            OrderStatus.CONFIRMED.toString(), OrderStatus.PROCESSING.toString(),
            OrderStatus.PROCESSING.toString(), OrderStatus.READY_FOR_PICKUP.toString(),
            OrderStatus.READY_FOR_PICKUP.toString(), OrderStatus.PICKED_UP.toString(),
            OrderStatus.PICKED_UP.toString(), OrderStatus.SHIPPED.toString(),
            OrderStatus.SHIPPED.toString(), OrderStatus.ARRIVED_AT_DESTINATION.toString(),
            OrderStatus.ARRIVED_AT_DESTINATION.toString(), OrderStatus.OUT_FOR_DELIVERY.toString(),
            OrderStatus.OUT_FOR_DELIVERY.toString(), OrderStatus.DELIVERED.toString()
    );

    public OrderStatusForTest(OrderService orderService){
        this.orderService = orderService;
    }
    public boolean updateOrderStatusDeliveredForTest(Long orderId, OrderStatus status){

        while(status != OrderStatus.DELIVERED){
            status = OrderStatus.valueOf(nextFulfillmentStatusMap.get(status.toString()));
            orderService.updateOrderStatus(orderId, status);
            System.out.println("FOR TEST: Order ID: " + orderId + " updated to status: " + status);
        }

        return true;
    }
}
