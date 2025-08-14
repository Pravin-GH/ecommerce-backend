package com.ecommerce.order_service.utils;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Utility class for generating unique order numbers
 */
@Component
public class OrderNumberGenerator {
    
    private static final String ORDER_PREFIX = "ORD-";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    
    /**
     * Generates a unique order number with format: ORD-YYYYMMDD-UUID
     */
    public static String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(DATE_FORMAT);
        String uuidPart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return String.format("%s%s-%s", ORDER_PREFIX, datePart, uuidPart);
    }
}
