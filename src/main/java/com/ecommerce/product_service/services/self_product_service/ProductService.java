package com.ecommerce.product_service.services.self_product_service;

import com.ecommerce.product_service.exceptions.CategoryNotFoundException;
import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.exceptions.InvalidProductDetailsException;
import com.ecommerce.product_service.exceptions.ProductNotFoundException;
import com.ecommerce.product_service.models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

    Page<Product> findProductsByCategoryId(long categoryId, Pageable pageable) throws CategoryNotFoundException,
            ProductNotFoundException;

    Product getProductById(long id) throws ProductNotFoundException;

    List<Product> getAllProducts() throws ProductNotFoundException;

    Product createProduct(Product product) throws InvalidProductDetailsException, InvalidCategoryDetailsException, ProductNotFoundException, CategoryNotFoundException;

    Product updateProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException;

    Product replaceProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException;

    void deleteProduct(long id) throws ProductNotFoundException;

    Page<Product> findProductsByCategoryIdAndSearchKeyword(Long categoryId, String searchKeyword, String sortField, String sortDir, Pageable pageable);

    Page<Product> findProductsBySearchKey(Object o, String searchKeyword, String sortField, String sortDir, Pageable pageable);
}
