package com.ecommerce.product_service.models;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "products")
public class Product extends BaseModel {
    private String title;
    private String description;
    private Double price;
    private String imageUrl;
    @ManyToOne
    private Category category;

    public String validateCreateProduct() {
        StringBuilder errors = new StringBuilder();
        if (title == null || title.isEmpty()) {
            errors.append("Product Title cannot be empty.\n");
        }

        if (price == null || price < 0) {
            errors.append("Price can't be negative.\n");
        }
        if (category == null) {
            errors.append("Category cannot be null.\n");
        }

//        errors.append(category.validateUpdateReplaceCategory());
        return errors.toString();
    }

    public String validateUpdateReplaceProduct() {
        StringBuilder errors = new StringBuilder();

        if (title == null || title.isEmpty()) {
            errors.append("Product Title cannot be empty.\n");
        }

        if (price == null || price < 0) {
            errors.append("Price can't be negative.\n");
        }
        if (category == null) {
            errors.append("Category cannot be null.\n");
        }
//        errors.append(category.validateUpdateReplaceCategory());
        return errors.toString();
    }
}
