package com.ecommerce.product_service.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity//(name = "products")
public class Product extends BaseModel {
    private String title;
    @Column(length = 1000)
    private String description;
    private Double price;
    @Column(length = 1000)
    private String imageUrl;
//Below allows to save product only and not the associated  category
    @ManyToOne(optional = false)
//Below saves the associated category as well when saving product
//    @ManyToOne(cascade = CascadeType.PERSIST, optional = false) // optional = false means category cannot be null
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
