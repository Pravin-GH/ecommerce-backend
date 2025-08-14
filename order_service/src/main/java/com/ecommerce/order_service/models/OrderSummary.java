package com.ecommerce.order_service.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity(name = "order_summary")
@Table(name = "order_summary")
public class OrderSummary extends BaseModel {

@Column(nullable = false, unique = true, length = 50)
    private String orderNumber;
    
@PositiveOrZero @Column(nullable = false)
    private Long totalItems;

@NotNull @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalOrderAmount;

@Column(precision = 12, scale = 2)
    private BigDecimal totalDiscount;

@Column(precision = 12, scale = 2)
    private BigDecimal totalTax;

@NotNull @Column(name = "total_amount_to_pay", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmountToPay;

@Column(precision = 12, scale = 2)
    private BigDecimal totalShippingCost;

@NotNull @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private OrderStatus orderStatus;

@OneToMany(mappedBy = "orderSummary", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;

@NotNull @Column(nullable = false, length = 36)
    private String userId;

@Column(length = 100)
    private String userName;

@Column(length = 50)
    private String deliveryMethod;

@Column(length = 100)
    private String trackingNumber;

@Enumerated(EnumType.STRING)
@Column(length = 20)
    private ShipmentStatus shipmentStatus;

@Column
    private LocalDateTime deliveryDate;

@Enumerated(EnumType.STRING) @Column(length = 20)
    private PaymentStatus paymentStatus;

@Column
    private LocalDateTime paymentDate;
@Column
    private String paymentTransactionId;

@Enumerated(EnumType.STRING) @Column(length = 20)
    private PaymentMethod paymentMethod;

@Column(length = 3, columnDefinition = "CHAR(3)")
    private String currency;

@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
@JoinColumn(referencedColumnName = "id")
    private OrderAddress shippingAddress;

@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
@JoinColumn(referencedColumnName = "id")
    private OrderAddress billingAddress;

/*
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "delivery_address_id", referencedColumnName = "id")
    private OrderAddress deliveryAddress;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "billing_address_id", referencedColumnName = "id")
    private OrderAddress billingAddress;
*/


    // Helper methods
    public boolean isPaid() {
        return paymentStatus == PaymentStatus.CAPTURED || 
               paymentStatus == PaymentStatus.SETTLED || 
               paymentStatus == PaymentStatus.REFUNDED;
    }

    public BigDecimal getTotalBeforeDiscountAndTax() {
        BigDecimal amount = totalOrderAmount != null ? totalOrderAmount : BigDecimal.ZERO;
        BigDecimal shipping = totalShippingCost != null ? totalShippingCost : BigDecimal.ZERO;
        BigDecimal discount = totalDiscount != null ? totalDiscount : BigDecimal.ZERO;
        BigDecimal tax = totalTax != null ? totalTax : BigDecimal.ZERO;

        return amount.add(shipping).subtract(discount).subtract(tax);
    }

    public BigDecimal getTotalAfterDiscountAndTax() {
        BigDecimal amount = totalOrderAmount != null ? totalOrderAmount : BigDecimal.ZERO;
        BigDecimal shipping = totalShippingCost != null ? totalShippingCost : BigDecimal.ZERO;
        BigDecimal discount = totalDiscount != null ? totalDiscount : BigDecimal.ZERO;
        BigDecimal tax = totalTax != null ? totalTax : BigDecimal.ZERO;

        return amount.add(shipping).subtract(discount).add(tax);
    }
}
