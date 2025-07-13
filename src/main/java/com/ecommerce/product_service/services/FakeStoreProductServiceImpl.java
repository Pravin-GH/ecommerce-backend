package com.ecommerce.product_service.services;

import com.ecommerce.product_service.dtos.fake_store.FakeStoreProductDto;
import com.ecommerce.product_service.models.Category;
import com.ecommerce.product_service.models.Product;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Stream;

@Service("fakeStoreProductService")
public class FakeStoreProductServiceImpl implements ProductService{

    private final RestTemplate restTemplate;
    private String url = "https://fakestoreapi.com/products/";


    public FakeStoreProductServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Product getProductById(long id) {
        String url = "https://fakestoreapi.com/products/" + id;
        FakeStoreProductDto fakeStoreProductDto = restTemplate.getForObject(url, FakeStoreProductDto.class);
        return prepareProduct(fakeStoreProductDto);
    }

    @Override
    public List<Product> getAllProducts() {
        FakeStoreProductDto[] fakeStoreProductDtos = restTemplate.getForObject(url, FakeStoreProductDto[].class);

        assert fakeStoreProductDtos != null;
        return Stream.of(fakeStoreProductDtos)
                .map(this::prepareProduct)
                .toList();
    }

    @Override
    public Product createProduct(Product product) {
        FakeStoreProductDto fakeStoreProductDto = prepareFakeStoreProductDto(product);

        fakeStoreProductDto = restTemplate.postForObject(url, fakeStoreProductDto, FakeStoreProductDto.class);

        return prepareProduct(fakeStoreProductDto);
    }

    @Override
    public Product updateProduct(long id, Product product) {
        FakeStoreProductDto fakeStoreProductDto = prepareFakeStoreProductDto(product);

//        fakeStoreProductDto = restTemplate.patchForObject (url, fakeStoreProductDto, FakeStoreProductDto.class);
//Since Patch is not supported by Fate Store API, we use Put/Exchange method
//        fakeStoreProductDto = restTemplate.patchForObject (url + id, fakeStoreProductDto, FakeStoreProductDto.class, id);
        fakeStoreProductDto = restTemplate.exchange(url + id, HttpMethod.PUT,
                new HttpEntity<>(fakeStoreProductDto), FakeStoreProductDto.class).getBody();

        return prepareProduct(fakeStoreProductDto);
    }

    @Override
    public Product replaceProduct(long id, Product product) {
        FakeStoreProductDto fakeStoreProductDto = prepareFakeStoreProductDto(product);
//        Since put method does not return the updated object, we use exchange method
//        fakeStoreProductDto = restTemplate.put(url, fakeStoreProductDto, FakeStoreProductDto.class);
        fakeStoreProductDto = restTemplate.exchange(url + id, HttpMethod.PUT,
                new HttpEntity<>(fakeStoreProductDto), FakeStoreProductDto.class).getBody();
        return prepareProduct(fakeStoreProductDto);
    }

    @Override
    public void deleteProduct(long id) {
        restTemplate.delete(url + id);
    }

    public Product prepareProduct(FakeStoreProductDto fakeStoreProductDto) {
        Product product = new Product();
        if(fakeStoreProductDto == null) return product;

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

    public FakeStoreProductDto prepareFakeStoreProductDto(Product product) {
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
