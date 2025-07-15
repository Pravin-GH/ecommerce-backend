package com.ecommerce.product_service.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "categories")
public class Category extends BaseModel {
//    @Column(name = "categoryName")
    private String categoryName;
    private String description;
}
