package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.dtos.CategoryReqDto;
import com.ecommerce.product_service.dtos.CategoryResDto;
import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.models.Category;
import com.ecommerce.product_service.repositories.CategoryRepository;
import com.ecommerce.product_service.services.self_product_service.SelfCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {
    SelfCategoryService selfCategoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    public CategoryController(SelfCategoryService selfCategoryService) {
        this.selfCategoryService = selfCategoryService;
    }

/*
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResDto> getSingleCategory(@PathVariable Long id) throws InvalidCategoryDetailsException {
        CategoryResDto categoryResDto = prepareCategoryRes(selfCategoryService.getSingleCategory(id));
        return new ResponseEntity<>(categoryResDto, HttpStatus.OK);
    }
*/

    @GetMapping({"", "/"})
    public ResponseEntity<List<CategoryResDto>> getAllCategories() throws InvalidCategoryDetailsException {
        List<CategoryResDto> allCategoryResDto = prepareCategoryRes(selfCategoryService.getAllCategories());
        return new ResponseEntity<>(allCategoryResDto, HttpStatus.OK);
    }

    @PostMapping({"", "/"})
    public ResponseEntity<CategoryResDto> addCategory(@RequestBody CategoryReqDto categoryReqDto) throws InvalidCategoryDetailsException {
        Category category = prepareCategory(categoryReqDto);
        category = selfCategoryService.createCategory(category);
        return new ResponseEntity<>(prepareCategoryRes(category), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CategoryResDto> updateCategory(@PathVariable Long id, @RequestBody CategoryReqDto categoryReqDto) throws InvalidCategoryDetailsException {
        Category category = prepareCategory(categoryReqDto);
        category = selfCategoryService.updateCategory(id, category);
        return new ResponseEntity<>(prepareCategoryRes(category), HttpStatus.ACCEPTED);
    }


    @PutMapping("/{id}")
    public ResponseEntity<CategoryResDto> replaceCategory(@PathVariable Long id, @RequestBody CategoryReqDto categoryReqDto) throws InvalidCategoryDetailsException {
        Category category = prepareCategory(categoryReqDto);
        category = selfCategoryService.replaceCategory(id, category);
        return new ResponseEntity<>(prepareCategoryRes(category), HttpStatus.ACCEPTED);
    }

    @DeleteMapping({"/{id}", "/{id}/"})
    public ResponseEntity<CategoryResDto> deleteCategory(@PathVariable Long id) throws InvalidCategoryDetailsException {
        Category category = selfCategoryService.deleteCategory(id);
        return new ResponseEntity<>(prepareCategoryRes(category), HttpStatus.ACCEPTED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        return categoryRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

//    @DeleteMapping("/{id}")
//    public ResponseEntity<CategoryResDto> deleteCategory(Long id) throws InvalidCategoryDetailsException {
//        return new ResponseEntity<>(prepareCategoryRes(selfCategoryService.deleteCategory(id)), HttpStatus.ACCEPTED);
//    }

    private Category prepareCategory(CategoryReqDto categoryReqDto) throws InvalidCategoryDetailsException {
        if (categoryReqDto == null) {
            throw new InvalidCategoryDetailsException("Category request data cannot be null.");
        }
        Category category = new Category();
        category.setId(categoryReqDto.getId() == null ? 0L : categoryReqDto.getId());
        category.setCategoryName(categoryReqDto.getCategoryName());
        category.setDescription(categoryReqDto.getDescription());
        String result = category.validateCreateCategory();

        if (!(result == null || result.isEmpty())) {
            throw new InvalidCategoryDetailsException(result);
        }

        return category;
    }

    private CategoryResDto prepareCategoryRes(Category category) {
        if (category == null) {
            return null;
        }

        CategoryResDto categoryResDto = new CategoryResDto();
        categoryResDto.setId(category.getId());
        categoryResDto.setCategoryName(category.getCategoryName());
        categoryResDto.setDescription(category.getDescription());

        return categoryResDto;
    }

    private List<CategoryResDto> prepareCategoryRes(List<Category> allCategories) {
        if (allCategories.isEmpty()) {
            return List.of();
        }

        List<CategoryResDto> allCategoryResDto = new ArrayList<>();
        for(Category category : allCategories) {
            CategoryResDto categoryResDto = prepareCategoryRes(category);
            allCategoryResDto.add(categoryResDto);
        }
        return allCategoryResDto;
    }
}
