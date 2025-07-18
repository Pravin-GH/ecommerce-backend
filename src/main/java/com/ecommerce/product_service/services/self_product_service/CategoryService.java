package com.ecommerce.product_service.services.self_product_service;

import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.models.Category;

import java.util.List;

public interface CategoryService {

    Category getSingleCategory(Long id) throws InvalidCategoryDetailsException;

    List<Category> getAllCategories() throws InvalidCategoryDetailsException;

    Category createCategory(Category category) throws InvalidCategoryDetailsException;

    Category updateCategory(Long id, Category category) throws InvalidCategoryDetailsException;

    Category replaceCategory(Long id, Category category) throws InvalidCategoryDetailsException;

    Category deleteCategory(Long id) throws InvalidCategoryDetailsException;

}
