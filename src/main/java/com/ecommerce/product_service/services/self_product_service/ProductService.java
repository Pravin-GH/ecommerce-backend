package com.ecommerce.product_service.services.self_product_service;

import com.ecommerce.product_service.exceptions.CategoryNotFoundException;
import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.exceptions.InvalidProductDetailsException;
import com.ecommerce.product_service.exceptions.ProductNotFoundException;
import com.ecommerce.product_service.models.Product;

import java.util.List;

public interface ProductService {
    /**
     * Retrieves a product by its ID.
     * @param id the ID of the product
     * @return the product with the specified ID
     */
    Product getProductById(long id) throws ProductNotFoundException;

    /**
     * Retrieves all products.
     * @return a list of all products
     */
    List<Product> getAllProducts() throws ProductNotFoundException;

    /**
     * Creates a new product.
     * @param product the product to create
     * @return the created product with id
     */
    Product createProduct(Product product) throws InvalidProductDetailsException, InvalidCategoryDetailsException, ProductNotFoundException, CategoryNotFoundException;

    /**
     * Updates an existing product.
     * @param id      the ID of the product to update
     * @param product the updated product data
     * @return the updated product
     */
    Product updateProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException;

    /**
     * Replaces an existing product.
     * @param id      the ID of the product to update
     * @param product the updated product data
     * @return the replaced product for the provided ID
     */
    Product replaceProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException;

    /**
     * Deletes a product by its ID.
     * @param id the ID of the product to delete
     */
    void deleteProduct(long id) throws ProductNotFoundException;
}
