package com.ecommerce.product_service.services.fake_store_service;

import com.ecommerce.product_service.configuration.ApplicationConfig;
import com.ecommerce.product_service.dtos.fake_store.FakeStoreProductDto;
import com.ecommerce.product_service.exceptions.CategoryNotFoundException;
import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.exceptions.InvalidProductDetailsException;
import com.ecommerce.product_service.exceptions.ProductNotFoundException;
import com.ecommerce.product_service.models.Category;
import com.ecommerce.product_service.models.Product;
import com.ecommerce.product_service.services.self_product_service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service("fakeStoreProductService")
public class FakeStoreProductServiceImpl implements ProductService {

    private final RestTemplate restTemplate;
//    private String url = "https://fakestoreapi.com/products/";


    public FakeStoreProductServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Page<Product> findProductsByCategoryId(long categoryId, Pageable pageable) throws CategoryNotFoundException, ProductNotFoundException {
        return null;
    }

    @Override
    public Product getProductById(long id) throws ProductNotFoundException {
        FakeStoreProductDto fakeStoreProductDto = restTemplate.getForObject(ApplicationConfig.getUrlPrefix() + id, FakeStoreProductDto.class);
        if (fakeStoreProductDto == null) {
            throw new ProductNotFoundException("Product with ID " + id + " not found.");
        }
        return prepareProduct(fakeStoreProductDto);
    }

//    @SneakyThrows
    @Override
    public List<Product> getAllProducts() throws ProductNotFoundException {
        FakeStoreProductDto[] fakeStoreProductDtos = restTemplate.getForObject(ApplicationConfig.getUrlPrefix(), FakeStoreProductDto[].class);

        if (fakeStoreProductDtos == null || fakeStoreProductDtos.length == 0) {
            return List.of(); // Return an empty list if no products are found
        }
//        assert fakeStoreProductDtos != null;
        List<Product> list = new ArrayList<>();
        for (FakeStoreProductDto fakeStoreProductDto : fakeStoreProductDtos) {
            Product product = prepareProduct(fakeStoreProductDto);
            list.add(product);
        }
        return list;
// Commented to avoid using @SneakyThrows annotation, to keep clarity on exceptions being thrown
//        return Stream.of(fakeStoreProductDtos)
//                .map(this::prepareProduct)
//                .toList();

    }

    @Override
    public Product createProduct(Product product) throws InvalidProductDetailsException, InvalidCategoryDetailsException, ProductNotFoundException {
        FakeStoreProductDto fakeStoreProductDto = prepareFakeStoreProductDto(product);


        fakeStoreProductDto = restTemplate.postForObject(ApplicationConfig.getUrlPrefix(), fakeStoreProductDto, FakeStoreProductDto.class);

        return prepareProduct(fakeStoreProductDto);
    }

    @Override
    public Product updateProduct(long id, Product product) throws ProductNotFoundException, CategoryNotFoundException
            , InvalidProductDetailsException, InvalidCategoryDetailsException {
        FakeStoreProductDto fakeStoreProductDto = prepareFakeStoreProductDto(product);

//        fakeStoreProductDto = restTemplate.patchForObject (url, fakeStoreProductDto, FakeStoreProductDto.class);
//Since Patch is not supported by Fate Store API, we use Put/Exchange method
//        fakeStoreProductDto = restTemplate.patchForObject (url + id, fakeStoreProductDto, FakeStoreProductDto.class, id);
        fakeStoreProductDto = restTemplate.exchange(ApplicationConfig.getUrlPrefix() + id, HttpMethod.PUT,
                new HttpEntity<>(fakeStoreProductDto), FakeStoreProductDto.class).getBody();

        return prepareProduct(fakeStoreProductDto);
    }

    @Override
    public Product replaceProduct(long id, Product product) throws ProductNotFoundException,
            CategoryNotFoundException, InvalidProductDetailsException, InvalidCategoryDetailsException {
        FakeStoreProductDto fakeStoreProductDto = prepareFakeStoreProductDto(product);
//        Since put method does not return the updated object, we use exchange method
//        fakeStoreProductDto = restTemplate.put(url, fakeStoreProductDto, FakeStoreProductDto.class);
        fakeStoreProductDto = restTemplate.exchange(ApplicationConfig.getUrlPrefix() + id, HttpMethod.PUT,
                new HttpEntity<>(fakeStoreProductDto), FakeStoreProductDto.class).getBody();
        return prepareProduct(fakeStoreProductDto);
    }

    @Override
    public void deleteProduct(long id) {//throws ProductNotFoundException} throws ProductNotFoundException {
        restTemplate.delete(ApplicationConfig.getUrlPrefix() + id);
    }

    @Override
    public Page<Product> findProductsByCategoryIdAndSearchKeyword(Long categoryId, String searchKeyword, String sortField, String sortDir, Pageable pageable) {
        return null;
    }

    @Override
    public Page<Product> findProductsBySearchKey(Object o, String searchKeyword, String sortField, String sortDir, Pageable pageable) {
        return null;
    }

    public Product prepareProduct(FakeStoreProductDto fakeStoreProductDto) throws ProductNotFoundException {
        Product product = new Product();
        if(fakeStoreProductDto == null || fakeStoreProductDto.getTitle() == null) {
            throw new ProductNotFoundException("Product not found with the provided ID.");
        }

        product.setId(fakeStoreProductDto.getId());
        product.setTitle(fakeStoreProductDto.getTitle());
        product.setDescription(fakeStoreProductDto.getDescription());
        product.setPrice(fakeStoreProductDto.getPrice());
        product.setImageUrl(fakeStoreProductDto.getImageUrl());

        Category category = new Category();
        category.setCategoryName(fakeStoreProductDto.getCategory());
        product.setCategory(category);

        return product;
    }

    public FakeStoreProductDto prepareFakeStoreProductDto(Product product) throws InvalidProductDetailsException,
            InvalidCategoryDetailsException {
        if(product == null || product.getTitle() == null) {
            throw new InvalidProductDetailsException("Product details are invalid or incomplete.");
        }
        if(product.getCategory() == null || product.getCategory().getCategoryName() == null){
            throw new InvalidCategoryDetailsException("Category details are invalid or incomplete.");
        }
        FakeStoreProductDto fakeStoreProductDto = new FakeStoreProductDto();
        fakeStoreProductDto.setId(product.getId());
        fakeStoreProductDto.setTitle(product.getTitle());
        fakeStoreProductDto.setDescription(product.getDescription());
        fakeStoreProductDto.setPrice(product.getPrice());
        fakeStoreProductDto.setImageUrl(product.getImageUrl());
        fakeStoreProductDto.setCategory(product.getCategory().getCategoryName());

        return fakeStoreProductDto;
    }

}
