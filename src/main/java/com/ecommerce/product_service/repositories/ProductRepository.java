package com.ecommerce.product_service.repositories;

import com.ecommerce.product_service.models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByTitle(String title);

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND " +
           "(LOWER(p.title) LIKE LOWER(CONCAT('%', :searchKeyword, '%')) " +
           "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :searchKeyword, '%')))")
    Page<Product> findProductsByCategoryIdAndKeyword(@Param("categoryId") Long categoryId,
                                               @Param("searchKeyword") String searchKeyword,
                                               Pageable pageable);

    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.title) LIKE LOWER(CONCAT('%', :searchKeyword, '%')) " +
           "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :searchKeyword, '%'))")
    Page<Product> findProductsBySearchKey(@Param("searchKeyword") String searchKeyword, Pageable pageable);
}
