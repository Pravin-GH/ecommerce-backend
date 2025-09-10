package com.ecommerce.order_service.controllers;

import com.ecommerce.order_service.dtos.CreateOrderReqDto;
import com.ecommerce.order_service.dtos.CreateOrderResDto;
import com.ecommerce.order_service.dtos.OrderResDto;
import com.ecommerce.order_service.configs.GlobalExceptionHandler;
import com.ecommerce.order_service.exceptions.InvalidOrderDetailsException;
import com.ecommerce.order_service.exceptions.OrderNotFoundException;
import com.ecommerce.order_service.mappers.AddressMapper;
import com.ecommerce.order_service.models.OrderStatus;
import com.ecommerce.order_service.models.PaymentMethod;
import com.ecommerce.order_service.services.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ecommerce.order_service.models.OrderAddress;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@ContextConfiguration(classes = {OrderController.class, GlobalExceptionHandler.class})
class OrderControllerTest {

    @MockBean
    private OrderService orderService;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public OrderController orderController(OrderService orderService) {
            return new OrderController(orderService);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private OrderController orderController;

    private CreateOrderResDto sampleOrderResponse;
    private CreateOrderReqDto createOrderReqDto;

    @BeforeEach
    void setUp() {
        // Setup sample order response
        OrderResDto orderResDto = OrderResDto.builder()
                .id(1L)
                .orderNumber("ORD-12345")
                .userId("user123")
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.SUBMITTED)
                .subtotal(new BigDecimal("99.99"))
                .tax(new BigDecimal("9.99"))
                .shippingCost(new BigDecimal("10.00"))
                .total(new BigDecimal("119.98"))
                .build();
                
        sampleOrderResponse = new CreateOrderResDto();
        sampleOrderResponse.setOrderResDto(orderResDto);
        sampleOrderResponse.setPaymentLink("https://payment.example.com/123");

        // Create shipping address
        OrderAddress shippingAddress = new OrderAddress();
        shippingAddress.setName("John Doe");
        shippingAddress.setPhone("+1234567890");
        shippingAddress.setLine1("123 Main St");
        shippingAddress.setCity("New York");
        shippingAddress.setState("NY");
        shippingAddress.setZip("10001");
        shippingAddress.setCountry("US");

        // Create billing address (same as shipping for test)
        OrderAddress billingAddress = new OrderAddress();
        billingAddress.setName("John Doe");
        billingAddress.setPhone("+1234567890");
        billingAddress.setLine1("123 Main St");
        billingAddress.setCity("New York");
        billingAddress.setState("NY");
        billingAddress.setZip("10001");
        billingAddress.setCountry("US");

        // Create sample order items
        CreateOrderReqDto.OrderItemReqDto item1 = new CreateOrderReqDto.OrderItemReqDto();
        item1.setProductId("prod123");
        item1.setProductName("Test Product");
        item1.setSku("SKU123");
        item1.setQuantity(2);
        item1.setUnitPrice(new BigDecimal("49.99"));
        item1.setDiscount(BigDecimal.ZERO);
        item1.setTax(new BigDecimal("4.50"));

        // Setup sample create order request
        createOrderReqDto = new CreateOrderReqDto();
        createOrderReqDto.setUserId("user123");
        createOrderReqDto.setItems(List.of(item1));
        createOrderReqDto.setShippingAddress(AddressMapper.toDto(shippingAddress));
        createOrderReqDto.setBillingAddress(AddressMapper.toDto(billingAddress));
        createOrderReqDto.setPaymentMethod(PaymentMethod.CREDIT_CARD);
    }

    @Test
    void createOrder_ShouldReturnCreatedOrder() throws Exception, InvalidOrderDetailsException {
        when(orderService.createOrder(ArgumentMatchers.any(CreateOrderReqDto.class))).thenReturn(sampleOrderResponse);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createOrderReqDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderResDto.orderNumber", is(sampleOrderResponse.getOrderResDto().getOrderNumber())))
                .andExpect(jsonPath("$.orderResDto.userId", is(sampleOrderResponse.getOrderResDto().getUserId())))
                .andExpect(jsonPath("$.paymentLink", is(sampleOrderResponse.getPaymentLink())));
    }

    @Test
    void getOrderByNumber_ShouldReturnOrder() throws Exception {
        // Create a sample order response
        OrderResDto orderResDto = OrderResDto.builder()
                .id(1L)
                .orderNumber("ORD-12345")
                .userId("user123")
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.SUBMITTED)
                .subtotal(new BigDecimal("99.99"))
                .tax(new BigDecimal("9.99"))
                .shippingCost(new BigDecimal("10.00"))
                .total(new BigDecimal("119.98"))
                .build();
                
        when(orderService.getOrderByNumber(anyString())).thenReturn(orderResDto);

        mockMvc.perform(get("/orders/number/ORD-12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber", is("ORD-12345")))
                .andExpect(jsonPath("$.userId", is("user123")));
    }

    @Test
    void getUserOrders_ShouldReturnUserOrders() throws Exception {
        // Create a list of OrderResDto (not CreateOrderResDto since getUserOrders returns List<OrderResDto>)
        OrderResDto order1 = OrderResDto.builder()
                .id(1L)
                .orderNumber("ORD-12345")
                .userId("user123")
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.SUBMITTED)
                .subtotal(new BigDecimal("99.99"))
                .tax(new BigDecimal("9.99"))
                .shippingCost(new BigDecimal("10.00"))
                .total(new BigDecimal("119.98"))
                .build();
                
        OrderResDto order2 = OrderResDto.builder()
                .id(2L)
                .orderNumber("ORD-67890")
                .userId("user123")
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PROCESSING)
                .subtotal(new BigDecimal("149.99"))
                .tax(new BigDecimal("14.99"))
                .shippingCost(new BigDecimal("15.00"))
                .total(new BigDecimal("179.98"))
                .build();
                
        List<OrderResDto> orders = Arrays.asList(order1, order2);
        when(orderService.getUserOrders(anyString())).thenReturn(orders);

        mockMvc.perform(get("/orders/user/user123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].userId", is("user123")))
                .andExpect(jsonPath("$[1].userId", is("user123")));
    }

    @Test
    void updateOrderStatus_ShouldUpdateStatus() throws Exception {
        OrderResDto updatedOrder = OrderResDto.builder()
                .id(1L)
                .orderNumber("ORD-12345")
                .status(OrderStatus.PROCESSING)
                .build();

        when(orderService.updateOrderStatus(anyLong(), any(OrderStatus.class))).thenReturn(updatedOrder);

        mockMvc.perform(patch("/orders/1/status")
                        .param("status", "PROCESSING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(OrderStatus.PROCESSING.name())));
    }

    @Test
    void cancelOrder_ShouldCancelOrder() throws Exception {
        OrderResDto cancelledOrder = OrderResDto.builder()
                .id(1L)
                .orderNumber("ORD-12345")
                .status(OrderStatus.CANCELLED)
                .build();

        when(orderService.cancelOrder(anyLong())).thenReturn(cancelledOrder);

        mockMvc.perform(delete("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(OrderStatus.CANCELLED.name())));
    }

    @Test
    void hasUserPurchasedProduct_ShouldReturnPurchaseStatus() throws Exception {
        Map<String, Integer> response = new HashMap<>();
        response.put("456", 1);
        when(orderService.hasUserPurchasedProduct(anyString(), anyString())).thenReturn(response);

        // The response is a map with productId as key and count as value
        // Using proper JSON path to access map values
        mockMvc.perform(get("/orders/purchase/check")
                        .param("userId", "user123")
                        .param("productId", "456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['456']").value(1));
    }

    @Test
    void hasUserPurchasedProducts_ShouldReturnPurchaseStatusMap() throws Exception {
        Map<String, Integer> expectedResponse = new HashMap<>();
        expectedResponse.put("456", 1);
        expectedResponse.put("789", 0);
        
        when(orderService.hasUserPurchasedProducts(anyString(), anyList())).thenReturn(expectedResponse);

        // The response is a map with productIds as keys and counts as values
        // Using proper JSON path to access map values
        mockMvc.perform(get("/orders/purchase/check-multiple")
                        .param("userId", "user123")
                        .param("productIds", "456,789"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['456']").value(1))
                .andExpect(jsonPath("$['789']").value(0));
    }

    @Test
    void createOrder_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        CreateOrderReqDto invalidDto = new CreateOrderReqDto(); // Missing required fields

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOrderByNumber_WhenNotFound_ShouldReturnNotFound() throws Exception {
        when(orderService.getOrderByNumber(anyString())).thenThrow(new OrderNotFoundException("Order not found"));

        mockMvc.perform(get("/orders/number/NONEXISTENT"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createOrder_WithInvalidDetails_ShouldReturnBadRequest() throws Exception, InvalidOrderDetailsException {
        // Given
        String errorMessage = "Invalid order details: missing required fields";
        when(orderService.createOrder(any(CreateOrderReqDto.class)))
                .thenThrow(new InvalidOrderDetailsException(errorMessage));

        // When/Then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createOrderReqDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid order details"))
                .andExpect(jsonPath("$.message").value(errorMessage));
    }
}
