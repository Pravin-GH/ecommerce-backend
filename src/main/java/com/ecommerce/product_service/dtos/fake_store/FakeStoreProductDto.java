package com.ecommerce.product_service.dtos.fake_store;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FakeStoreProductDto {
    private long id;
    private String title;
    private String description;
    private double price;
    private String imageUrl;
    private String category;
}