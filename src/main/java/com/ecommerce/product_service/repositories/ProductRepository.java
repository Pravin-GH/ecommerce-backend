package com.ecommerce.product_service.repositories;

import com.ecommerce.product_service.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Override
    Optional<Product> findById(Long productId);

    @Override
    List<Product> findAll();

    List<Product> findAllByTitle(String title);

    @Override
    Product  save(Product product);
}
