package com.ecommerce.order_service.dtos;

import com.ecommerce.order_service.models.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class CreateOrderResDto {
    String paymentLink;
    OrderResDto orderResDto;
}
