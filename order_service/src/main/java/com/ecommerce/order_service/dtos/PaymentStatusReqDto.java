package com.ecommerce.order_service.dtos;

import com.ecommerce.order_service.models.PaymentStatus;
import com.ecommerce.order_service.models.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class PaymentStatusReqDto {
    private Long paymentId;              // internal id from payment service
    private Long orderId;
    private PaymentStatus newPaymentStatus; // CAPTURED, FAILED, REFUNDED, etc.

    // Additional helpful fields
    private String providerTransactionId;   // Stripe PI/charge id
    private String paymentProvider;         // e.g., STRIPE
    private PaymentMethod paymentMethod;    // CARD/UPI/etc.
    private String currency;
    private BigDecimal amountPaid;          // captured amount
    private BigDecimal totalRefundedAmount; // cumulative refunds if any
    private String receiptUrl;              // receipt link
    private LocalDateTime paymentStatusUpdatedAt; // optional timestamp
    private List<RefundDetailsDto> refunds; // List of all individual refunds (optional, for new flows)
}
