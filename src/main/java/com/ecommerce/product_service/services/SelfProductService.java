package com.ecommerce.product_service.services;

import com.ecommerce.product_service.configuration.ApplicationConfig;
import com.ecommerce.product_service.exceptions.CategoryNotFoundException;
import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.exceptions.InvalidProductDetailsException;
import com.ecommerce.product_service.exceptions.ProductNotFoundException;
import com.ecommerce.product_service.models.Category;
import com.ecommerce.product_service.models.Product;
import com.ecommerce.product_service.repositories.CategoryRepository;
import com.ecommerce.product_service.repositories.ProductRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("ProductServiceImpl")
@Primary
public class SelfProductService implements ProductService {

    ProductRepository productRepository;
    CategoryRepository categoryRepository;

    public SelfProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }
    @Override
    public Product getProductById(long id) throws ProductNotFoundException {
        Optional<Product> productOptional = productRepository.findById(id);//.orElseThrow(ProductNotFoundException::new );
        if(productOptional.isEmpty()) {
            throw new ProductNotFoundException("Product with ID " + id + " not found.");
        }

        return productOptional.get();
    }

    @Override
    public List<Product> getAllProducts() throws ProductNotFoundException {
        List<Product> productList = productRepository.findAll();
        if(!productList.isEmpty()) {
            return productList;
        }
        return List.of();
    }

    @Override
    public Product createProduct(Product product) throws InvalidProductDetailsException, InvalidCategoryDetailsException, ProductNotFoundException, CategoryNotFoundException {

        validateCreateProductCategory(product);

        Category category = getCategoryIfExists(product, ApplicationConfig.createCategoryWithNewProduct);

        if(category == null){
            if(!ApplicationConfig.createCategoryWithNewProduct) {
                throw new CategoryNotFoundException("New Category with Product cannot be created! Category with ID " + product.getCategory().getId() +
                        " & Category Name " + product.getCategory().getCategoryName() + " not exists.");
            }
            category = createCategory(product.getCategory().getCategoryName(), product.getCategory().getDescription());
        }

        product.setCategory(category);
        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException
                , InvalidProductDetailsException, InvalidCategoryDetailsException {

        Product updatedProduct = validateUpdateReplaceProductAndCategory(id, product);
        Category category = getCategoryIfExists(product, ApplicationConfig.createCategoryWithUpdateReplaceProduct);

        category = (category == null) ? createCategory(product.getCategory().getCategoryName(),
                product.getCategory().getDescription()) : category;

        updatedProduct.setTitle(product.getTitle());
        updatedProduct.setDescription(product.getDescription());
        updatedProduct.setPrice(product.getPrice());
        updatedProduct.setImageUrl(product.getImageUrl());
        updatedProduct.setCategory(category);
        productRepository.save(updatedProduct);

        return updatedProduct;
    }

    @Override
    public Product replaceProduct(long id, Product product) throws ProductNotFoundException,
            CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException {

        Product existingProduct = validateUpdateReplaceProductAndCategory(id, product);
        Category category = getCategoryIfExists(product, ApplicationConfig.createCategoryWithUpdateReplaceProduct);

        category = (category == null) ? createCategory(product.getCategory().getCategoryName(),
                product.getCategory().getDescription()) : category;

        product.setCategory(category);
        productRepository.save(product);

        return product;
    }

    @Override
    public void deleteProduct(long id) throws ProductNotFoundException {
        productRepository.deleteById(id);
    }

    private void validateCreateProductCategory(Product product) throws InvalidProductDetailsException,
            InvalidCategoryDetailsException, ProductNotFoundException {

        Optional<Product> existingProductOptional = productRepository.findById(product.getId());
        if(existingProductOptional.isPresent()) {
            throw new ProductNotFoundException("Product with provided ID " + product.getId() + " already exists.");
        }

        validateProductAndCategoryDetails(product);
    }

    private Product validateUpdateReplaceProductAndCategory(long id, Product product) throws InvalidProductDetailsException,
            InvalidCategoryDetailsException, ProductNotFoundException {

        Optional<Product> productOptional = productRepository.findById(id);//.orElseThrow(ProductNotFoundException:: new );
        if(productOptional.isEmpty()) {
            throw new ProductNotFoundException("Product with ID " + id + " not found.");
        }
        if(Long.compare(productOptional.get().getId(), product.getId()) != 0) {
            throw new ProductNotFoundException("Product IDs " + id + " & " + product.getId() + "provided do not match.");
        }

        validateProductAndCategoryDetails(product);

        return productOptional.get();
    }

    private void validateProductAndCategoryDetails(Product product) throws InvalidProductDetailsException,
            InvalidCategoryDetailsException {
        if(product.getTitle() == null || product.getTitle().isEmpty() || product.getPrice() < 0) {
            throw new InvalidProductDetailsException("Invalid Product details. Please check product title, price");
        }

        if(product.getCategory() == null || product.getCategory().getId() < 0 ||
                (!isCategoryIdPresent(product) && !isCategoryNamePresent(product))) {
            throw new InvalidCategoryDetailsException("Invalid Category details. Please check category id & category name.");
        }

    }


    private Category getCategoryIfExists(Product product, boolean createNewCategory) throws CategoryNotFoundException {
        Long categoryId = product.getCategory().getId();
        String categoryName = product.getCategory().getCategoryName();

        Optional<Category> categoryOptional = categoryRepository.findById(categoryId);
        Category category = categoryOptional.orElse(null);

        if(category == null && categoryId > 0) {
            throw new CategoryNotFoundException("Category with ID: " + categoryId + " not found.");
        }

        category = (category == null) ? categoryRepository.findByCategoryName(categoryName).orElse(null) : category;

        if(category == null && !createNewCategory) {
            throw new CategoryNotFoundException("New Category with Product cannot be created! Category with ID" +
                    " " + product.getCategory().getId() + " & Category Name " + product.getCategory().getCategoryName() + " not exists.");
        }

        if(category != null && !categoryName.equals("") && !category.getCategoryName().equals(categoryName)){
            throw new CategoryNotFoundException("Category ID: " + categoryId + " & Category Name: " + categoryName +
                    " do not match with existing category.");
        }

        return category;
    }

    private Category createCategory(String categoryName, String categoryDescription){
        Category category = new Category();
        category.setCategoryName(categoryName);
        category.setDescription(categoryDescription);
        category = categoryRepository.save(category);

        return category;
    }

    private boolean isProductIdPresent (Product product) {
        return product.getId() > 0;
    }

    private boolean isProductTitlePresent(Product product) {
        return product.getTitle() != null && !product.getTitle().isEmpty();
    }

    private boolean isCategoryIdPresent(Product product) {
        return product.getCategory().getId() > 0;
    }

    private boolean isCategoryNamePresent(Product product) {
        return product.getCategory().getCategoryName() != null && !product.getCategory().getCategoryName().isEmpty();
    }

}
