package com.ecommerce.product_service.models;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Product extends BaseModel {
    private String title;
    private String description;
    private double price;
    private String imageUrl;
    private Category category;
}
