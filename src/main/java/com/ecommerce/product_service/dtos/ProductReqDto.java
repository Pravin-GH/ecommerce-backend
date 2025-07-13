package com.ecommerce.product_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProductReqDto {
    private long id;
    private String title;
    private String description;
    private double price;
    private String imageUrl;
    private long categoryId;
    private String categoryName;

}
