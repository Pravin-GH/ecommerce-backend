package com.ecommerce.product_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CategoryReqDto {
    private Long Id;
    private String categoryName;
    private String description;
}
