package com.ecommerce.product_service.repositories;

import com.ecommerce.product_service.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Override
    List<Category> findAll();

    @Override
    Optional<Category> findById(Long categoryId);

    Optional<Category> findByCategoryName(String categoryName);

    Optional<Category> findByIdAndCategoryName(Long id, String categoryName);

    @Override
    Category save(Category category);

    //    boolean existsByIdAndCategoryName(Long id, String categoryName);

//    boolean existsByCategoryName(String categoryName);


}
