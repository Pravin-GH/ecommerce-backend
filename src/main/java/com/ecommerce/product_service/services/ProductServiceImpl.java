package com.ecommerce.product_service.services;

import com.ecommerce.product_service.exceptions.CategoryNotFoundException;
import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.exceptions.InvalidProductDetailsException;
import com.ecommerce.product_service.exceptions.ProductNotFoundException;
import com.ecommerce.product_service.models.Product;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("ProductServiceImpl")
@Primary
public class ProductServiceImpl implements ProductService {
    @Override
    public Product getProductById(long id) throws ProductNotFoundException {
        return null;
    }

    @Override
    public List<Product> getAllProducts() throws ProductNotFoundException {
        return List.of();
    }

    @Override
    public Product createProduct(Product product) throws InvalidProductDetailsException, InvalidCategoryDetailsException, ProductNotFoundException {
        return null;
    }

    @Override
    public Product updateProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException {
        return null;
    }

    @Override
    public Product replaceProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException {
        return null;
    }

    @Override
    public void deleteProduct(long id) throws ProductNotFoundException {

    }
}
