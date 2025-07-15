package com.ecommerce.product_service.services;

import com.ecommerce.product_service.exceptions.CategoryNotFoundException;
import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.exceptions.InvalidProductDetailsException;
import com.ecommerce.product_service.exceptions.ProductNotFoundException;
import com.ecommerce.product_service.models.Product;
import com.ecommerce.product_service.repositories.ProductRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("ProductServiceImpl")
@Primary
public class SelfProductService implements ProductService {

    ProductRepository productRepository;

    public SelfProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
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
    public Product createProduct(Product product) throws InvalidProductDetailsException, InvalidCategoryDetailsException, ProductNotFoundException {

        return null;
    }

    @Override
    public Product updateProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException {
        Optional<Product> productOptional = productRepository.findById(id);//.orElseThrow(ProductNotFoundException:: new );
        if(productOptional.isEmpty()) {
            throw new ProductNotFoundException("Product with ID " + id + " not found.");
        }

        productOptional.get().setTitle(product.getTitle());
        productOptional.get().setDescription(product.getDescription());
        productOptional.get().setPrice(product.getPrice());
        productOptional.get().setImageUrl(product.getImageUrl());
        productOptional.get().setCategory(product.getCategory());

        productRepository.save(productOptional.get());

        return product;
    }

    @Override
    public Product replaceProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException {
        return null;
    }

    @Override
    public void deleteProduct(long id) throws ProductNotFoundException {

    }
}
