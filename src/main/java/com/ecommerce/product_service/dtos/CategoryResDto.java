package com.ecommerce.product_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CategoryResDto {
    private Long id;
    private String categoryName;
    private String description;
}
