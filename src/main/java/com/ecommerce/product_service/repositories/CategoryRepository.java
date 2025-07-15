package com.ecommerce.product_service.repositories;

import com.ecommerce.product_service.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

}
