package com.ecommerce.order_service.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity(name = "order_summary")
@Table(name = "order_summary")
public class OrderSummary extends BaseModel {

@Column(nullable = false, unique = true, length = 50)
    private String orderNumber;

@Column
    private String promoCode;
    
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

@NotNull
@Enumerated(EnumType.STRING)
@Column(nullable = false, length = 50, columnDefinition = "varchar(50)")
    private OrderStatus orderStatus;

@Column
    private LocalDateTime orderStatusUpdatedAt;

//  ************* Delivery Details
    @Column
    private LocalDateTime deliveredAt;
    
    @Column(length = 100)
    private String recipientName;
    
    @Column(length = 50)
    private String recipientRelationship;
    
    @Column(columnDefinition = "TEXT")
    private String deliveryNotes;
    
    @Column
    private String deliveryProof;
    
    @Column(length = 100)
    private String deliveryPersonName;
    
    @Column(length = 20)
    private String deliveryPersonContact;
    
    @Column
    private Integer deliveryAttempts = 0;
    
    @Column
    private Boolean isDelivered = false;
    
    @Column
    private Integer deliveryFailedAttempts = 0;
    
    @Column(length = 255)
    private String deliveryFailureReason;

@OneToMany(mappedBy = "orderSummary", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems = new ArrayList<>();

@Column
    private Long parentOrderId;
@Column
    private String parentOrderNumber;
@Column
    private String notes;

// ******* User Details

@NotNull @Column(nullable = false, length = 36)
    private String userId;

@Column(length = 100)
    private String userName;

@Column(length = 100)
    private String phone;

@Column(length = 100)
    private String email;

// ******* Delivery Details

@Column(length = 100)
    private String carrierName;
@Column
    private String serviceType;
@Column
    private LocalDateTime estimatedDeliveryDate;
@Column(length = 1000)
    private String trackingUrl;
@Column
    private String shippingNotes;
@Column
    private LocalDateTime shippedAt;

@Column(length = 50)
    private String deliveryMethod;

@Column(length = 100)
    private String trackingNumber;

@Enumerated(EnumType.STRING)
@Column(length = 20)
    private ShipmentStatus shipmentStatus;

@Column
    private LocalDateTime deliveryDate;

// ******* Payment Details

@Column
    private Long paymentId;

@Enumerated(EnumType.STRING) @Column(length = 20)
    private PaymentStatus paymentStatus;

@Column
    private LocalDateTime paymentStatusDate;

@Column
    private String paymentTransactionId;

@Enumerated(EnumType.STRING) @Column(length = 20)
    private PaymentMethod paymentMethod;

@Column(length = 3, columnDefinition = "CHAR(3)")
    private String currency = "INR";

    // Link existing pre-created addresses by id only; allow sharing across orders
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "shipping_address_id", referencedColumnName = "id", nullable = false, unique = false)
    private OrderAddress shippingAddress;

//@OneToOne(fetch = FetchType.LAZY)
//@JoinColumn(name = "billing_address_id", referencedColumnName = "id")
//    private OrderAddress billingAddress;

    private Long billingAddressId;
// ******* Refund Details

@Column
    private Long refundId;
@Column
    private Long refundTransactionId;
@Column
    private LocalDateTime refundDate;
@Column
    private BigDecimal refundAmount;

@Column(precision = 12, scale = 2)
    private BigDecimal amountPaid;

@Column(precision = 12, scale = 2)
    private BigDecimal totalRefundedAmount;

@Column(length = 1000)
    private String receiptUrl;

@Column(length = 20)
    private String paymentProvider; // e.g., STRIPE

@Column(length = 255)
    private String providerTransactionId; // PI/charge id

/*
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "delivery_address_id", referencedColumnName = "id")
    private OrderAddress deliveryAddress;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "billing_address_id", referencedColumnName = "id")
    private OrderAddress billingAddress;
*/

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
        this.orderStatusUpdatedAt = LocalDateTime.now();
    }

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

    // Helpers to assign address by id (useful in service/mappers)
    public void setShippingAddressId(Long id) {
        if (id == null) {
            this.shippingAddress = null;
        } else {
            OrderAddress ref = new OrderAddress();
            ref.setId(id);
            this.shippingAddress = ref;
        }
    }
    public Long getShippingAddressId() {
        return this.shippingAddress != null ? this.shippingAddress.getId() : null;
    }

//    public void setBillingAddressId(Long id) {
//        if (id == null) {
//            this.billingAddress = null;
//        } else {
//            OrderAddress ref = new OrderAddress();
//            ref.setId(id);
//            this.billingAddress = ref;
//        }
//    }
//    public Long getBillingAddressId() {
//        return this.billingAddress != null ? this.billingAddress.getId() : null;
//    }
}
