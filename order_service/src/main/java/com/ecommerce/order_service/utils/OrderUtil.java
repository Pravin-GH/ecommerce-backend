package com.ecommerce.order_service.utils;
import com.ecommerce.order_service.dtos.CreateOrderReqDto;
import com.ecommerce.order_service.exceptions.InvalidOrderDetailsException;
import com.ecommerce.order_service.models.OrderItem;
import com.ecommerce.order_service.models.OrderItemStatus;
import com.ecommerce.order_service.models.OrderStatus;
import com.ecommerce.order_service.models.OrderSummary;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class OrderUtil {

    // Cache of ISO-3166 alpha-2 country codes for fast validation
    private static final Set<String> ISO2_COUNTRIES = new HashSet<>(Arrays.asList(Locale.getISOCountries()));
    // Normalize incoming country code to ISO-3166 alpha-2 (2 letters). Returns null if invalid.

    public static void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == newStatus) {
            throw new IllegalStateException("Order is already in status: " + currentStatus);
        }

        // Special case for CANCELLED status - only allow from certain statuses
        if (newStatus == OrderStatus.CANCELLED) {
            if (currentStatus.isPONC()) { // PONC = Paid Or Non-Cancellable
                throw new IllegalStateException(
                        String.format("Cannot cancel order in %s status", currentStatus));
            }
            return;
        }

        // Use the enum's validation if available
        if (!currentStatus.isValidStatusTransition(newStatus)) {
            throw new IllegalStateException(
                    String.format("Invalid status transition from %s to %s", currentStatus, newStatus));
        }
    }

    public static void validateOrderItem(CreateOrderReqDto.OrderItemReqDto itemDto) {
        if (itemDto.getProductId() == null || itemDto.getProductId().trim().isEmpty()) {
            throw new InvalidOrderDetailsException("Product ID is required for all items");
        }

        if (itemDto.getQuantity() <= 0) {
            throw new InvalidOrderDetailsException("Quantity must be greater than 0 for product: " + itemDto.getProductId());
        }

        if (itemDto.getUnitPrice() == null || itemDto.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderDetailsException("Unit price must be greater than 0 for product: " + itemDto.getProductId());
        }

        // TODO: Add inventory validation here
        // checkProductAvailability(itemDto.getProductId(), itemDto.getQuantity());
    }

    public static List<OrderItem> createAndValidateOrderItems(List<CreateOrderReqDto.OrderItemReqDto> itemDtos,
                                                  OrderSummary order) {
        return itemDtos.stream()
//            .peek(this::validateOrderItem)
                .peek(OrderUtil::validateOrderItem)
                .map(itemDto -> createOrderItem(itemDto, order))
                .collect(Collectors.toList());
    }

    public static OrderItem createOrderItem(CreateOrderReqDto.OrderItemReqDto itemDto, OrderSummary order) {
        OrderItem item = new OrderItem();
        item.setOrderSummary(order);
        item.setProductId(itemDto.getProductId());
        item.setProductSku(itemDto.getSku());
        item.setProductName(itemDto.getProductName());
        item.setProductImageUrl(itemDto.getProductImageUrl());
        item.setQuantity(itemDto.getQuantity());
        item.setUnitPrice(itemDto.getUnitPrice());
        item.setDiscountAmount(itemDto.getDiscount());
        item.setTaxAmount(itemDto.getTax());
        item.setTotalPrice(OrderCalculator.calculateItemTotal(
                itemDto.getUnitPrice(),
                itemDto.getQuantity(),
                itemDto.getDiscount(),
                itemDto.getTax()
        ));
        item.setItemStatus(OrderItemStatus.ORDERED);

        // Add the item to the order's items list to maintain the bidirectional relationship
        if (order.getOrderItems() == null) {
            order.setOrderItems(new ArrayList<>());
        }
        order.getOrderItems().add(item);

        return item;
    }

    public static OrderItemStatus mapToItemStatus(OrderStatus orderStatus) throws InvalidOrderDetailsException {
        return switch (orderStatus) {
            case ON_HOLD -> OrderItemStatus.ON_HOLD;
            case SHIPPED -> OrderItemStatus.SHIPPED;
            case DELIVERED -> OrderItemStatus.DELIVERED;
            case CANCELLED -> OrderItemStatus.CANCELLED;
            case RETURNED -> OrderItemStatus.RETURNED;
            case REFUNDED -> OrderItemStatus.REFUNDED;
            default -> null; // No corresponding item status
        };
    }

    public static void validateOrderCanBeCancelled(OrderSummary order) {
        // Cannot cancel already cancelled orders
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order is already cancelled");
        }

        // Cannot cancel orders that are already shipped or delivered
        if (order.getOrderStatus().isPONC()) {
            throw new IllegalStateException(
                    String.format("Cannot cancel order in %s status", order.getOrderStatus())
            );
        }

        // Add any additional business rules here
        // For example, check if cancellation is within the allowed time window
        // or if the order is already being processed
    }

    public static void validateCreateOrderRequest(CreateOrderReqDto createOrderReqDto) {
        if (createOrderReqDto == null) {
            throw new InvalidOrderDetailsException("Order request cannot be null");
        }

        if (createOrderReqDto.getItems() == null || createOrderReqDto.getItems().isEmpty()) {
            throw new InvalidOrderDetailsException("Order must contain at least one item");
        }

        if (createOrderReqDto.getUserId() == null || createOrderReqDto.getUserId().trim().isEmpty()) {
            throw new InvalidOrderDetailsException("User ID is required");
        }

        if (createOrderReqDto.getBillingAddress() == null) {
            throw new InvalidOrderDetailsException("Billing address is required");
        }

        if (createOrderReqDto.getShippingAddress() == null) {
            throw new InvalidOrderDetailsException("Shipping address is required");
        }

        if (createOrderReqDto.getPaymentMethod() == null) {
            throw new InvalidOrderDetailsException("Payment method is required");
        }
    }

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

    public static boolean equalsNullable(Object a, Object b) {
        return (a == null && b == null) || (a != null && a.equals(b));
    }

    public static void setOrderAddressesFromDto(OrderSummary order, Long billingAddressId,
                                          Long shippingAddressId) {
        // Set billing address directly from DTO
//        order.setBillingAddressId(AddressMapper.toEntity(billingAddress));
        order.setBillingAddressId(billingAddressId);

        // Set shipping address - use billing address if they are the same
//        order.setShippingAddress(AddressMapper.toEntity(shippingAddress));
        order.setShippingAddressId(shippingAddressId);
    }


    private static String formatOrderItemForEmailHtml(Object item) {
        if (item instanceof OrderItem oi) {
            StringBuilder sb = new StringBuilder();
            sb.append(escapeHtml(oi.getProductName()))
                    .append(" (Qty: ").append(oi.getQuantity())
                    .append(", Price: ").append(oi.getTotalPrice()).append(")");
            if (oi.getProductImageUrl() != null && !oi.getProductImageUrl().isBlank()) {
                sb.append("<br><img src='")
                        .append(escapeHtml(oi.getProductImageUrl()))
                        .append("' alt='Product Image' style='max-width:150px;max-height:150px;'>");
            }
            return sb.toString();
        } else if (item instanceof Map<?,?> map) {
            Object name = getMapValue(map, "productName", getMapValue(map, "product_name", "Item"));
            Object qty = getMapValue(map, "quantity", "");
            Object price = getMapValue(map, "totalPrice", getMapValue(map, "total_price", ""));
            Object imgUrl = getMapValue(map, "productImageUrl", getMapValue(map, "product_image_url", null));
            StringBuilder sb = new StringBuilder();
            sb.append(escapeHtml(String.valueOf(name)))
                    .append(" (Qty: ").append(qty)
                    .append(", Price: ").append(price).append(")");
            if (imgUrl != null && !imgUrl.toString().isBlank()) {
                sb.append("<br><img src='")
                        .append(escapeHtml(imgUrl.toString()))
                        .append("' alt='Product Image' style='max-width:100px;max-height:100px;'>");
            }
            return sb.toString();
        } else {
            return escapeHtml(String.valueOf(item));
        }
    }

    private static String formatOrderItemForEmail(Object item) {
        if (item instanceof OrderItem oi) {
            return String.format("- %s (Qty: %d, Price: %s)",
                    oi.getProductName(), oi.getQuantity(), oi.getTotalPrice());
        } else if (item instanceof Map<?,?> map) {
            Object name = getMapValue(map, "productName", getMapValue(map, "product_name", "Item"));
            Object qty = getMapValue(map, "quantity", "");
            Object price = getMapValue(map, "totalPrice", getMapValue(map, "total_price", ""));
            return String.format("- %s (Qty: %s, Price: %s)", name, qty, price);
        } else {
            return "- " + item;
        }
    }

    private static Object getMapValue(Map<?,?> map, String key, Object defaultValue) {
        if (map.containsKey(key)) {
            Object val = map.get(key);
            return val != null ? val : defaultValue;
        }
        return defaultValue;
    }

    //    Simple HTML escape for text
    private static String escapeHtml(Object text) {
        if (text == null) return "";
        return String.valueOf(text)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static String formatGiftOrderEmailHtml(String message, OrderSummary order, Map<String, Object> paymentDetails, Map<String, String> productDescriptions) {
        StringBuilder sb = new StringBuilder();
        // Message at the top, as raw HTML, larger font
        if (message != null && !message.isBlank()) {
            sb.append("<div style='font-size:1.6em;margin-bottom:18px;'>").append(message).append("</div>");
        }
        sb.append("<table border='1' cellpadding='7' cellspacing='0' style='border-collapse:collapse;font-size:1em;min-width:400px;'>");
        // Order #
        sb.append("<tr><td><b>Order #</b></td><td>").append(escapeHtml(order.getOrderNumber())).append("</td></tr>");
        // Items
        sb.append("<tr><td><b>Items</b></td><td>");
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            sb.append("<table border='0' cellpadding='3' cellspacing='0'>");
            for (OrderItem item : order.getOrderItems()) {
                sb.append("<tr><td style='padding-bottom:8px;'>");
                if (item.getProductImageUrl() != null && !item.getProductImageUrl().isBlank()) {
                    sb.append("<img src='").append(escapeHtml(item.getProductImageUrl())).append("' alt='Product Image' style='max-width:100px;max-height:100px;vertical-align:middle;margin-right:8px;'>");
                }
                sb.append("<span style='vertical-align:middle;'>")
                        .append(escapeHtml(item.getProductName()))
                        .append(" (Qty: ").append(item.getQuantity())
                        .append(", Price: ").append(item.getTotalPrice()).append(")</span>");
                sb.append("</td></tr>");
            }
            sb.append("</table>");
        } else {
            sb.append("None");
        }
        sb.append("</td></tr>");
        // Order Status
        sb.append("<tr><td><b>Order Status</b></td><td>").append(escapeHtml(String.valueOf(order.getOrderStatus()))).append("</td></tr>");
        // Total Amount
        sb.append("<tr><td><b>Total Amount</b></td><td>").append(escapeHtml(String.valueOf(order.getTotalOrderAmount()))).append("</td></tr>");
        // Receipt URL
        if (order.getReceiptUrl() != null && !order.getReceiptUrl().isBlank()) {
            sb.append("<tr><td><b>Receipt</b></td><td><a href='")
                    .append(escapeHtml(order.getReceiptUrl()))
                    .append("' target='_blank'>View Receipt</a></td></tr>");
        }
        // Payment details
        if (paymentDetails != null) {
            if (paymentDetails.get("amountPaid") != null) {
                sb.append("<tr><td><b>Amount Paid</b></td><td>")
                        .append(escapeHtml(String.valueOf(paymentDetails.get("amountPaid")))).append("</td></tr>");
            }
            if (paymentDetails.get("paymentId") != null) {
                sb.append("<tr><td><b>Payment Reference Id</b></td><td>")
                        .append(escapeHtml(String.valueOf(paymentDetails.get("paymentId")))).append("</td></tr>");
            }
        }
        sb.append("</table>");
        // Product Descriptions Section
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            sb.append("<div style='margin-top:24px;'><b>Product Specifications:</b></div>");
            for (OrderItem item : order.getOrderItems()) {
                String desc = (productDescriptions != null) ? productDescriptions.getOrDefault(item.getProductId(), "No description available.") : "No description available.";
                sb.append("<div style='margin-top:10px;'><span style='font-weight:bold;'>")
                        .append(escapeHtml(item.getProductName())).append(":</span><br>")
                        .append("<div style='margin-left:18px;font-size:1em;color:#333;'>")
                        .append(escapeHtml(desc).replace("\n", "<br>"))
                        .append("</div></div>");
            }
        }
        return sb.toString();
    }
    public static String formatOrderDetailsForEmail(Map<String, Object> details) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : details.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (value instanceof List<?> list) {
                sb.append(key).append(":\n");
                for (Object item : list) {
                    sb.append(formatOrderItemForEmail(item)).append("\n");
                }
            } else {
                sb.append(key).append(": ").append(value != null ? value : "").append("\n");
            }
        }
        return sb.toString();
    }

    public static String formatOrderDetailsForEmailHtml(Map<String, Object> details) {
        StringBuilder sb = new StringBuilder();
        sb.append("<table border='1' cellpadding='5' cellspacing='0' style='border-collapse:collapse;'>");
        for (Map.Entry<String, Object> entry : details.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            sb.append("<tr><td><b>").append(escapeHtml(key)).append("</b></td><td>");
            if ("Receipt URL".equalsIgnoreCase(key) && value != null && !value.toString().isBlank()) {
                sb.append("<a href='")
                        .append(escapeHtml(value.toString()))
                        .append("' target='_blank'>View Receipt</a>");
            } else if (value instanceof List<?> list) {
                sb.append("<table border='0' cellpadding='3' cellspacing='0'>");
                for (Object item : list) {
                    sb.append("<tr><td>").append(formatOrderItemForEmailHtml(item)).append("</td></tr>");
                }
                sb.append("</table>");
            } else {
                sb.append(value != null ? escapeHtml(value.toString()) : "");
            }
            sb.append("</td></tr>");
        }
        sb.append("</table>");
        return sb.toString();
    }


    public static String formatOrderSummaryForEmail(OrderSummary order) {
        StringBuilder sb = new StringBuilder();
        sb.append("Order Number: ").append(order.getOrderNumber()).append("\n");
        sb.append("Order Status: ").append(order.getOrderStatus()).append("\n");
        sb.append("Order Date: ").append(order.getCreatedAt()).append("\n");
        sb.append("Customer: ").append(order.getUserName()).append("\n");
        sb.append("Email: ").append(order.getEmail()).append("\n");
        sb.append("Phone: ").append(order.getPhone()).append("\n");
        sb.append("Payment Status: ").append(order.getPaymentStatus()).append("\n");
        sb.append("Payment Method: ").append(order.getPaymentMethod()).append("\n");
        sb.append("Total Amount: ").append(order.getTotalOrderAmount()).append("\n");
        sb.append("Amount To Pay: ").append(order.getTotalAmountToPay()).append("\n");
        sb.append("Currency: ").append(order.getCurrency()).append("\n");
        if (order.getPaymentId() != null) sb.append("Payment ID: ").append(order.getPaymentId()).append("\n");
        if (order.getPaymentTransactionId() != null) sb.append("Payment Txn ID: ").append(order.getPaymentTransactionId()).append("\n");
        if (order.getReceiptUrl() != null) sb.append("Receipt: ").append(order.getReceiptUrl()).append("\n");
        sb.append("\nItems:\n");
        if (order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                sb.append(formatOrderItemForEmail(item)).append("\n");
            }
        }
        return sb.toString();
    }

    public static String formatOrderSummaryForEmailHtml(OrderSummary order) {
        StringBuilder sb = new StringBuilder();
        sb.append("<table border='1' cellpadding='5' cellspacing='0' style='border-collapse:collapse;'>");
        sb.append("<tr><td><b>Order Number</b></td><td>").append(escapeHtml(String.valueOf(order.getOrderNumber()))).append("</td></tr>");
        sb.append("<tr><td><b>Order Status</b></td><td>").append(escapeHtml(String.valueOf(order.getOrderStatus()))).append("</td></tr>");
        sb.append("<tr><td><b>Order Date</b></td><td>").append(escapeHtml(String.valueOf(order.getCreatedAt()))).append("</td></tr>");
        sb.append("<tr><td><b>Customer</b></td><td>").append(escapeHtml(String.valueOf(order.getUserName()))).append("</td></tr>");
        sb.append("<tr><td><b>Email</b></td><td>").append(escapeHtml(String.valueOf(order.getEmail()))).append("</td></tr>");
        sb.append("<tr><td><b>Phone</b></td><td>").append(escapeHtml(String.valueOf(order.getPhone()))).append("</td></tr>");
        sb.append("<tr><td><b>Payment Status</b></td><td>").append(escapeHtml(String.valueOf(order.getPaymentStatus()))).append("</td></tr>");
        sb.append("<tr><td><b>Payment Method</b></td><td>").append(escapeHtml(String.valueOf(order.getPaymentMethod()))).append("</td></tr>");
        sb.append("<tr><td><b>Total Amount</b></td><td>").append(escapeHtml(String.valueOf(order.getTotalOrderAmount()))).append("</td></tr>");
        sb.append("<tr><td><b>Amount To Pay</b></td><td>").append(escapeHtml(String.valueOf(order.getTotalAmountToPay()))).append("</td></tr>");
        sb.append("<tr><td><b>Currency</b></td><td>").append(escapeHtml(String.valueOf(order.getCurrency()))).append("</td></tr>");
        if (order.getPaymentId() != null) sb.append("<tr><td><b>Payment ID</b></td><td>").append(escapeHtml(order.getPaymentId())).append("</td></tr>");
        if (order.getPaymentTransactionId() != null) sb.append("<tr><td><b>Payment Txn ID</b></td><td>").append(escapeHtml(order.getPaymentTransactionId())).append("</td></tr>");
        if (order.getReceiptUrl() != null) sb.append("<tr><td><b>Receipt</b></td><td><a href='")
                .append(escapeHtml(order.getReceiptUrl())).append("'>View Receipt</a></td></tr>");
        sb.append("<tr><td><b>Items</b></td><td>");
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            sb.append("<table border='0' cellpadding='3' cellspacing='0'>");
            for (OrderItem item : order.getOrderItems()) {
                sb.append("<tr><td>").append(formatOrderItemForEmailHtml(item)).append("</td></tr>");
            }
            sb.append("</table>");
        } else {
            sb.append("None");
        }
        sb.append("</td></tr>");
        sb.append("</table>");
        return sb.toString();
    }

    /**
     * Sends an HTML email for cancelled, returned, or replaced order items, including refund details if applicable.
     * @param order The order summary
     * @param items The list of affected order items
     * @param status The status (CANCELLED, RETURNED, REPLACED)
     * @param refundDetails Map of refund details (null for REPLACED)
     * @param recipientEmail The recipient's email address
     */
    public static String sendOrderStatusEmail(OrderSummary order, List<OrderItem> items, String status,
                                       Map<String, Object> refundDetails, String recipientEmail) {
        StringBuilder html = new StringBuilder();
        html.append("<html><body>");
        html.append("<h2>Order ").append(status).append(" Notification</h2>");
        html.append("<p>Order Number: <b>").append(order.getOrderNumber()).append("</b></p>");
        html.append("<p>Status: <b>").append(status).append("</b></p>");
        html.append("<h3>Items:</h3>");
        html.append("<table border='1' cellpadding='5' cellspacing='0'><tr><th>Product</th><th>SKU</th><th>Qty</th><th>Unit Price</th><th>Status</th></tr>");
        for (OrderItem item : items) {
            html.append("<tr>")
                .append("<td>").append(item.getProductName()).append("</td>")
                .append("<td>").append(item.getProductSku()).append("</td>")
                .append("<td>").append(item.getQuantity()).append("</td>")
                .append("<td>").append(item.getUnitPrice()).append("</td>")
                .append("<td>").append(item.getItemStatus()).append("</td>")
                .append("</tr>");
        }
        html.append("</table>");
        if (("CANCELLED".equals(status) || "RETURNED".equals(status)) && refundDetails != null && !refundDetails.isEmpty()) {
            html.append("<h3>Refund Details:</h3><ul>");
            for (Map.Entry<String, Object> entry : refundDetails.entrySet()) {
                html.append("<li>").append(entry.getKey()).append(": <b>").append(entry.getValue()).append("</b></li>");
            }
            html.append("</ul>");
        }
        html.append("<p>If you have any questions, please contact our support team.</p>");
        html.append("</body></html>");

//        System.out.println("[EMAIL to " + recipientEmail + "] Subject: Order " + status + " Notification\n" + html);
        return html.toString();
    }

}
