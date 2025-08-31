package com.ecommerce.product_service.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.engine.internal.Cascade;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Setter
@Getter
@Entity(name = "categories")
public class Category extends BaseModel {
//    @Column(name = "categoryName")
    @Column(unique = true, nullable = false)
    private String categoryName;
    private String description;
    private String categoryType; //e.g. Electronics, Clothing, etc.
//Defa7ult Cascade type - does not allow to delete category if products are present
//    @OneToMany(mappedBy = "category")
//Below allows & removes associated products when category is deleted
//FetchType.LAZY is default, but explicitly mentioned for clarity
// In order to fetch products lazily, must use
// @Transactional in the service method - can't apply selectively to set of queries - all queries in method will be
// considered as part of transaction
/*
    @OneToMany(mappedBy = "category", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY) //FetchType.EAGER)
//{CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH})
    List<Product> productList;
*/


    public String validateCreateCategory() {
        StringBuilder result = new StringBuilder();
        if(super.getId() != 0) {
            result.append("For new Category, Id should be default (0). If trying to update or replace " +
                    "existing category use the appropriate actions<br>");
        }
        if (categoryName == null || categoryName.isEmpty()) {
            result.append("Category name cannot be empty.<br>>");
        }

        return result.toString();
    }

    public String validateUpdateReplaceCategory() {
        StringBuilder result = new StringBuilder();
        if(super.getId() < 0) {
            result.append("Category Id: ").append(super.getId()).append(" can't be negative\n");
        }

        if (!(isIdPresent() || isCategoryNamePresent())) {
            result.append("Category Id & name, both cannot be empty.\n");
        }

        return result.toString();
    }

    public boolean isIdPresent() {
        return super.getId() > 0;
    }

    public boolean isCategoryNamePresent() {
        return categoryName != null && !categoryName.isEmpty();
    }

    public String toString() {
        return "Category{" +
                "id=" + super.getId() +
                ", categoryName='" + categoryName + '\'' +
                ", description='" + description + '\'' +
                '}';
    }

    public boolean equalsIgnoreEmpty(String categoryName) {
        if (categoryName == null || categoryName.isEmpty()) //categoryName.equals("")
            return true;

        if (this.categoryName == null)
            return false;

        return this.categoryName.equals(categoryName);
    }

    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category category)) return false;
        if (!super.equals(o)) return false;
//        Category category = (Category) o;

        if (categoryName == null || category.categoryName == null)
            return false;

        return categoryName.equals(category.categoryName);
    }

    public boolean equals(String categoryName) {

        if (this.categoryName == null || categoryName == null)
            return false;

        return this.categoryName.equals(categoryName);
    }
}
