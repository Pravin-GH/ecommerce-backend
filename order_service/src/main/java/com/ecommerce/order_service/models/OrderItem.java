package com.ecommerce.order_service.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
//@Builder
@Entity(name = "order_items")
@Table(name = "order_items")
public class OrderItem extends BaseModel {

@NotBlank @Column(nullable = false, updatable = false)
    private String productId;

@NotBlank @Column(nullable = false)
    private String productSku;

@NotBlank @Column(nullable = false)
    private String productName;

@Column(length = 1000)
    private String productImageUrl;


@Min(1) @Column(nullable = false)
    private Integer quantity;

@NotNull @Column(nullable = false, precision = 12, scale = 2)
@DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal unitPrice;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "order_id", nullable = false, updatable = false)
    private OrderSummary orderSummary;

// ******* Amount Details

@DecimalMin("0.00") @Column(precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

@DecimalMin("0.00") @Column(precision = 12, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

@DecimalMin("0.00") @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

// ******* Product Specifications

@DecimalMin("0.00") @Column
    private BigDecimal weight;

@Column(length = 10)
    private String weightUnit;

@Min(0) @Column
    private Integer returnWindowDays = 14;

@Enumerated(EnumType.STRING) // @Column(length = 20) - caused issue due to > length values, keeping it default
    private OrderItemStatus itemStatus = OrderItemStatus.PLACED;

// ******* Replacement Details

@Column(nullable = false)
    private boolean isReplacement = false;

@Column
    private Long replacedItemId;  // Reference to the original item that was replaced

@Column(nullable = false)
    private Integer replacementSequence = 0;  // Tracks how many times this item has been replaced

@Column
    private String replacementReason;

// ******* Return & Cancellation Details

@Column
    private boolean returnable = true;

@Column(length = 500)
    private String returnReason;

@Column(length = 500)
    private String cancellationReason;

@Column
    private Long refundId;

@Column
    private Long refundTransactionId;
@Column
    private LocalDateTime refundDate;

@DecimalMin("0.00") @Column(precision = 12, scale = 2)
    private BigDecimal refundAmount = BigDecimal.ZERO;

@Column
    private String notes;


    public BigDecimal calculateTotalPrice() {
        if (unitPrice == null || quantity == null) {
            throw new IllegalStateException("Unit price and quantity must be set");
        }
        
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal tax = taxAmount != null ? taxAmount : BigDecimal.ZERO;
        
        return subtotal.subtract(discount).add(tax);
    }

    public void updateTotalPrice() {
        this.totalPrice = calculateTotalPrice();
    }

    public boolean isEligibleForReturn() {
        return returnable && 
               itemStatus != OrderItemStatus.RETURNED &&
               itemStatus != OrderItemStatus.CANCELLED &&
               itemStatus != OrderItemStatus.REFUNDED;
    }

    public void markAsReturned(String reason, BigDecimal refundAmount) {
        this.itemStatus = OrderItemStatus.RETURNED;
        this.returnReason = reason;
        this.refundAmount = refundAmount != null ? refundAmount : BigDecimal.ZERO;
    }

    public void cancel(String reason) {
        this.itemStatus = OrderItemStatus.CANCELLED;
        this.cancellationReason = reason;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return isReturnable() == orderItem.isReturnable() &&
               Objects.equals(getId(), orderItem.getId()) &&
               Objects.equals(getOrderSummary(), orderItem.getOrderSummary()) &&
               Objects.equals(getProductId(), orderItem.getProductId()) &&
               Objects.equals(getProductSku(), orderItem.getProductSku()) &&
               Objects.equals(getUnitPrice(), orderItem.getUnitPrice()) &&
               Objects.equals(getQuantity(), orderItem.getQuantity());
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            getId(),
            getOrderSummary(),
            getProductId(),
            getProductSku(),
            getUnitPrice(),
            getQuantity(),
            isReturnable()
        );
    }

    @Override
    public String toString() {
        return "OrderItem{" +
               "id=" + getId() +
               ", productId='" + getProductId() + '\'' +
               ", productSku='" + getProductSku() + '\'' +
               ", productName='" + getProductName() + '\'' +
               ", quantity=" + getQuantity() +
               ", unitPrice=" + getUnitPrice() +
               ", itemStatus=" + getItemStatus() +
               ", orderSummaryId=" + (getOrderSummary() != null ? getOrderSummary().getId() : null) +
               '}';
    }
}
