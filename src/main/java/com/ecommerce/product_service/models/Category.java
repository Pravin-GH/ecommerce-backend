package com.ecommerce.product_service.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Entity(name = "categories")
public class Category extends BaseModel {
//    @Column(name = "categoryName")
    @Column(unique = true, nullable = false)
    private String categoryName;
    private String description;

    @OneToMany(mappedBy = "category")
    List<Product> productList;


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
        return categoryName != null || !categoryName.isEmpty();
    }

    public String toString() {
        return "Category{" +
                "id=" + super.getId() +
                ", categoryName='" + categoryName + '\'' +
                ", description='" + description + '\'' +
                '}';
    }

    public boolean equalsIgnoreEmpty(String categoryName) {
        if (categoryName == null || categoryName.equals(""))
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
