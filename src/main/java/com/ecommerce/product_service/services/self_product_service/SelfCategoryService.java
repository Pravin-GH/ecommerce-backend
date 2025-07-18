package com.ecommerce.product_service.services.self_product_service;

import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.models.Category;
import com.ecommerce.product_service.repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("selfCategoryService")
public class SelfCategoryService implements CategoryService {

    CategoryRepository categoryRepository;

    public SelfCategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Category getSingleCategory(Long categoryId) throws InvalidCategoryDetailsException {
        if (categoryId == null) throw new InvalidCategoryDetailsException("Invalid Category ID");
        return categoryRepository.findById(categoryId)
//                .orElse(null);
                .orElseThrow(() -> new InvalidCategoryDetailsException("Category with ID " + categoryId + " not found."));
    }

    @Override
    public List<Category> getAllCategories() throws InvalidCategoryDetailsException {
        List<Category> categoryList = categoryRepository.findAll();
        if (!categoryList.isEmpty()) {
            return categoryList;
        }
        return List.of();
    }

    @Override
    public Category createCategory(Category category) throws InvalidCategoryDetailsException {

        if (category == null) {
            throw new InvalidCategoryDetailsException("Category cannot be blank.");
        }

        String result = category.validateCreateCategory();
        if(!(result == null || result.isEmpty())) {
            throw new InvalidCategoryDetailsException(result);
        }

        Optional<Category> categoryOptional = categoryRepository.findByCategoryName(category.getCategoryName());
        if (categoryOptional.isPresent()) {
            throw new InvalidCategoryDetailsException("Category with name '" + categoryOptional.get().getCategoryName() + "' " +
                    "already exists with Id: " + categoryOptional.get().getId());// + " and description: '" + categoryOptional.get().getDescription() + "'.");
        }

        return categoryRepository.save(category);
    }

    @Override
    public Category updateCategory(Long id, Category category) throws InvalidCategoryDetailsException {
        String result = category.validateUpdateReplaceCategory();
        if (!(result == null || result.isEmpty())) {
            throw new InvalidCategoryDetailsException(result);
        }

        Optional<Category> existingCategoryOptional = categoryRepository.findById(id);
        if (existingCategoryOptional.isEmpty()) {
            throw new InvalidCategoryDetailsException("Category with ID " + id + " not found.");
        }

        if(!id.equals(category.getId())) {
            throw new InvalidCategoryDetailsException("Category ID in request body does not match the ID in the URL.");
        }

        Category existingCategory = existingCategoryOptional.get();

        if (category.getCategoryName() != null && !category.getCategoryName().isBlank()) {
            existingCategory.setCategoryName(category.getCategoryName());
        }
        if (category.getDescription() != null && !category.getDescription().isBlank()) {
            existingCategory.setDescription(category.getDescription());
        }

        return categoryRepository.save(existingCategory);
    }

    @Override
    public Category replaceCategory(Long id, Category category) throws InvalidCategoryDetailsException {
        String result = category.validateUpdateReplaceCategory();

        if (!(result == null || result.isEmpty())) {
            throw new InvalidCategoryDetailsException(result);
        }

        Optional<Category> existingCategoryOptional = categoryRepository.findById(id);
        if (existingCategoryOptional.isEmpty()) {
            throw new InvalidCategoryDetailsException("Category with ID " + id + " not found.");
        }
        if (!id.equals(category.getId())) {
            throw new InvalidCategoryDetailsException("Category ID in request body does not match the ID in the URL.");
        }
//        Category existingCategory = existingCategoryOptional.get();
//        existingCategory.setCategoryName(category.getCategoryName());
//        existingCategory.setDescription(category.getDescription());

        return categoryRepository.save(category);
    }

    @Override
    public Category deleteCategory(Long id) throws InvalidCategoryDetailsException {
        if (id == null) {
            throw new InvalidCategoryDetailsException("Invalid Category Id: " + id);
        }

        Optional<Category> categoryOptional = categoryRepository.findById(id);
        Category category = null;
        if (categoryOptional.isPresent()) {
            category = categoryOptional.get();
            categoryRepository.delete(category);
    }
        return category;
    }
}
