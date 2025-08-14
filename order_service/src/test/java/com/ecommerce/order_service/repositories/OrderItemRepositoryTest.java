package com.ecommerce.order_service.repositories;

import com.ecommerce.order_service.config.TestConfig;
import com.ecommerce.order_service.models.OrderItem;
import com.ecommerce.order_service.models.OrderStatus;
import com.ecommerce.order_service.models.OrderSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.core.env.Environment;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestConfig.class)
@Transactional(propagation = Propagation.NEVER) // Disable test transactions completely
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=update",
    "spring.test.database.replace=none",
    "spring.test.transaction.rollback.enabled=false",
    "spring.datasource.url=jdbc:mysql://localhost:3306/order_service?useSSL=false&allowPublicKeyRetrieval=true",
    "spring.datasource.username=order_service_user",
    "spring.datasource.password=secret",
    "spring.jpa.hibernate.ddl-auto=update",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect",
    // Ensure data is committed
    "spring.jpa.properties.hibernate.hbm2ddl.auto=update",
    "spring.jpa.properties.javax.persistence.schema-generation.database.action=update"
})
class OrderItemRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private Environment env;

    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private PlatformTransactionManager transactionManager;
    
    @Autowired
    private OrderSummaryRepository orderSummaryRepository;
    
//    @Autowired
//    private OrderItemRepository orderItemRepository;
    
    private TransactionStatus status;

    private OrderSummary createOrderSummary(String userId, OrderStatus status) {
        OrderSummary order = new OrderSummary();
        order.setOrderNumber("ORD-" + System.currentTimeMillis());
        order.setUserId(userId);
        order.setOrderStatus(status);
        order.setTotalItems(1L);
        order.setTotalOrderAmount(BigDecimal.valueOf(100.00));
        order.setTotalAmountToPay(BigDecimal.valueOf(100.00));
        return entityManager.persist(order);
    }

    private OrderItem createOrderItem(OrderSummary order, String productId) {
        OrderItem item = new OrderItem();
        item.setOrderSummary(order);
        item.setProductId(productId);
        item.setProductName("Test Product " + productId);
        item.setProductSku("SKU" + productId);
        item.setQuantity(1);
        item.setUnitPrice(BigDecimal.valueOf(100.00));
        item.setDiscountAmount(BigDecimal.ZERO);
        item.setTaxAmount(BigDecimal.ZERO);
        return entityManager.persist(item);
    }

    @BeforeEach
    void setUp() {
        System.out.println("Setting up test data...");
        System.out.println("Database URL: " + env.getProperty("spring.datasource.url"));
        
        // Create test data with manual transaction
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        
        transactionTemplate.execute(status -> {
            try {
                System.out.println("Creating test orders...");
                OrderSummary deliveredOrder1 = createOrderSummary("user1", OrderStatus.DELIVERED);
                OrderSummary deliveredOrder2 = createOrderSummary("user1", OrderStatus.DELIVERED);
                OrderSummary cancelledOrder = createOrderSummary("user1", OrderStatus.CANCELLED);
                OrderSummary otherUserOrder = createOrderSummary("user2", OrderStatus.DELIVERED);

                // Create order items
                System.out.println("Creating test order items...");
                createOrderItem(deliveredOrder1, "prod1");
                createOrderItem(deliveredOrder1, "prod2");
                createOrderItem(deliveredOrder2, "prod1");
                createOrderItem(cancelledOrder, "prod3");
                createOrderItem(otherUserOrder, "prod1");
                
                // Flush and clear to ensure data is written
                entityManager.flush();
                entityManager.clear();
                
                // Verify data was inserted by querying the repository
                Long orderCount = orderSummaryRepository.count();
                Long itemCount = orderItemRepository.count();
                
                System.out.println("Test data created successfully. Orders: " + orderCount + ", Items: " + itemCount);
                return null;
            } catch (Exception e) {
                status.setRollbackOnly();
                System.err.println("Error creating test data: " + e.getMessage());
                e.printStackTrace();
                throw e;
            }
        });
    }

    @AfterEach
    void tearDown() {
        // Clean up after each test if needed
        entityManager.clear();
    }

    @Test
    void countPurchasedProductByUser_ShouldReturnCorrectCount() {
        // Given
        String userId = "user1";
        String productId = "prod1";
        List<OrderStatus> statuses = List.of(OrderStatus.DELIVERED);

        // When
        int count = orderItemRepository.countPurchasedProductByUser(userId, productId, statuses);

        // Then
        assertThat(count).isEqualTo(2); // Should find 2 purchases of prod1 by user1 with DELIVERED status
    }

    @Test
    void countPurchasedProductByUser_WithNonExistingProduct_ShouldReturnZero() {
        // Given
        String userId = "user1";
        String productId = "non-existing";
        List<OrderStatus> statuses = List.of(OrderStatus.DELIVERED);

        // When
        int count = orderItemRepository.countPurchasedProductByUser(userId, productId, statuses);

        // Then
        assertThat(count).isZero();
    }

    @Test
    void countPurchasedProductsByUser_ShouldReturnCorrectCounts() {
        // Given
        String userId = "user1";
        List<String> productIds = List.of("prod1", "prod2", "prod3", "non-existing");
        List<OrderStatus> statuses = List.of(OrderStatus.DELIVERED);

        // When
        List<Object[]> results = orderItemRepository.countPurchasedProductsByUser(userId, productIds, statuses);
        Map<String, Integer> resultMap = results.stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> ((Long) arr[1]).intValue()
                ));

        // Then
        assertThat(resultMap)
                .hasSize(2) // Only prod1 and prod2 were purchased with DELIVERED status
                .containsEntry("prod1", 2) // prod1 appears in 2 orders
                .containsEntry("prod2", 1); // prod2 appears in 1 order
    }

    @Test
    void countPurchasedProductsByUser_WithEmptyProductList_ShouldReturnEmptyList() {
        // Given
        String userId = "user1";
        List<String> productIds = List.of();
        List<OrderStatus> statuses = List.of(OrderStatus.DELIVERED);

        // When
        List<Object[]> results = orderItemRepository.countPurchasedProductsByUser(userId, productIds, statuses);

        // Then
        assertThat(results).isEmpty();
    }
}
