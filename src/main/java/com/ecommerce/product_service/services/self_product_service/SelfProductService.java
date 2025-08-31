package com.ecommerce.product_service.services.self_product_service;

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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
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
    public Page<Product> findProductsByCategoryId(long categoryId, Pageable pageable) throws CategoryNotFoundException, ProductNotFoundException {
        Page<Product> products = productRepository.findByCategoryId(categoryId, pageable);
        if (products.isEmpty()) {
            throw new ProductNotFoundException("No products found for category id: " + categoryId);
        }
        return products;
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

        validateCreateProductAndCategory(product);

        Category category = getCategory(product, ApplicationConfig.createCategoryWithNewProduct);

        product.setCategory(category);

        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException
                , InvalidProductDetailsException, InvalidCategoryDetailsException {

        Product updatedProduct = validateUpdateProductAndCategory(id, product);

        if(product.getTitle() != null) updatedProduct.setTitle(product.getTitle());
        if(product.getDescription() != null) updatedProduct.setDescription(product.getDescription());
        if(product.getPrice() != null && product.getPrice() > 0) updatedProduct.setPrice(product.getPrice());
        if(product.getImageUrl() != null) updatedProduct.setImageUrl(product.getImageUrl());

        Category category = getCategory(product, ApplicationConfig.createCategoryWithUpdateReplaceProduct);
        updatedProduct.setCategory(category);

        productRepository.save(updatedProduct);

        return updatedProduct;
    }

    @Override
    public Product replaceProduct(long id, Product product) throws ProductNotFoundException,
            CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException {

        Product existingProduct = validateReplaceProductAndCategory(id, product);

        Category category = getCategory(product, ApplicationConfig.createCategoryWithUpdateReplaceProduct);
        product.setCategory(category);

        productRepository.save(product);

        return product;
    }

    @Override
    public void deleteProduct(long id) throws ProductNotFoundException {
        productRepository.deleteById(id);
    }

    @Override
    public Page<Product> findProductsByCategoryIdAndSearchKeyword(Long categoryId, String searchKeyword, String sortField, String sortDir, Pageable pageable) {
        Sort sort = Sort.by(sortField != null ? sortField : "name");
        sort = "desc".equalsIgnoreCase(sortDir) ? sort.descending() : sort.ascending();
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        return productRepository.findProductsByCategoryIdAndKeyword(categoryId, searchKeyword != null ? searchKeyword :
                "", sortedPageable);
    }

    @Override
    public Page<Product> findProductsBySearchKey(Object o, String searchKeyword, String sortField, String sortDir, Pageable pageable) {
        Sort sort = Sort.by(sortField != null ? sortField : "name");
        sort = "desc".equalsIgnoreCase(sortDir) ? sort.descending() : sort.ascending();
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        return productRepository.findProductsBySearchKey(searchKeyword != null ? searchKeyword : "", sortedPageable);
    }

    private void validateCreateProductAndCategory(Product product) throws InvalidProductDetailsException,
            InvalidCategoryDetailsException, ProductNotFoundException {

        String result = product.validateCreateProduct();
        if(result != null && !result.isEmpty())
            throw new InvalidProductDetailsException(result);

        result = product.getCategory().validateUpdateReplaceCategory();
        if(result != null && !result.isEmpty())
            throw new InvalidCategoryDetailsException(result);

        Optional<Product> existingProductOptional = productRepository.findById(product.getId());

        if(existingProductOptional.isPresent()) {
            throw new ProductNotFoundException("Product with provided ID " + product.getId() + " already exists.");
        }
    }
    private Product validateUpdateProductAndCategory(long id, Product product) throws InvalidProductDetailsException,
            InvalidCategoryDetailsException, ProductNotFoundException {

        Optional<Product> productOptional = productRepository.findById(id);//.orElseThrow(ProductNotFoundException:: new );
        if(productOptional.isEmpty()) {
            throw new ProductNotFoundException("Product with ID " + id + " not found.");
        }

        if(Long.compare(productOptional.get().getId(), product.getId()) != 0) {
            throw new ProductNotFoundException("Product IDs " + id + " & " + product.getId() + "provided do not match.");
        }

        String result = product.getCategory().validateUpdateReplaceCategory();
        if(result != null && !result.isEmpty())
            throw new InvalidCategoryDetailsException(result);

        return productOptional.get();
    }

    private Product validateReplaceProductAndCategory(long id, Product product) throws InvalidProductDetailsException,
            InvalidCategoryDetailsException, ProductNotFoundException {

        String result = product.validateUpdateReplaceProduct();
        if(result != null && !result.isEmpty())
            throw new InvalidProductDetailsException(result);

        result = product.getCategory().validateUpdateReplaceCategory();
        if(result != null && !result.isEmpty())
            throw new InvalidCategoryDetailsException(result);

        Optional<Product> productOptional = productRepository.findById(id);//.orElseThrow(ProductNotFoundException:: new );

        if(productOptional.isEmpty()) {
            throw new ProductNotFoundException("Product with ID " + id + " not found.");
        }

        if(Long.compare(productOptional.get().getId(), product.getId()) != 0) {
            throw new ProductNotFoundException("Product IDs " + id + " & " + product.getId() + "provided do not match.");
        }

        return productOptional.get();
    }

/*
    private void validateProductAndCategoryDetails(Product product) throws InvalidProductDetailsException,
            InvalidCategoryDetailsException {
        if(product.getTitle() == null || product.getTitle().isEmpty() || product.getPrice() < 0) {
            throw new InvalidProductDetailsException("Invalid Product details. Please check product title, price");
        }

        if(product.getCategory() == null || product.getCategory().getId() < 0 ||
                (!(isCategoryIdPresent(product) || isCategoryNamePresent(product)))) {
            throw new InvalidCategoryDetailsException("Invalid Category details. Please check category id & category name.");
        }

    }
*/

//    private Category getCategoryIfExists(Product product, boolean createNewCategory) throws CategoryNotFoundException {
    private Category getCategory(Product product, boolean createNewCategory) throws CategoryNotFoundException {

        Category category = product.getCategory();

        if(category.isIdPresent() && category.isCategoryNamePresent()) {
            Optional<Category> categoryOptional = categoryRepository.findByIdAndCategoryName(category.getId(), category.getCategoryName());
            category = categoryOptional.orElseThrow(() -> new CategoryNotFoundException("Category with ID " + product.getCategory().getId() +
                                                    " and Name " + product.getCategory().getCategoryName() + " not found."));
        } else if(category.isIdPresent()) {
            Optional<Category> categoryOptional = categoryRepository.findById(category.getId());
            category =
                    categoryOptional.orElseThrow(() -> new CategoryNotFoundException("Category with ID " + product.getCategory().getId() + " not found."));
        } else {
            category = categoryRepository.findByCategoryName(product.getCategory().getCategoryName()).orElse(null);
                    //.orElseThrow(() -> new CategoryNotFoundException("Category with name " + categoryName + " not " + "found."));
        }

        if(category == null && !createNewCategory)
            throw new CategoryNotFoundException("New Category with Product not allowed! Category with ID " + product.getCategory().getId() + " & Category Name " + product.getCategory().getCategoryName() + " not exists.");
        else if(category == null)
            category = createCategory(product.getCategory().getCategoryName(), product.getCategory().getDescription());

        return category;
    }

    private Category createCategory(String categoryName, String categoryDescription){
        Category category = new Category();
        category.setCategoryName(categoryName);
        category.setDescription(categoryDescription);
        category = categoryRepository.save(category);

        return category;
    }
}
