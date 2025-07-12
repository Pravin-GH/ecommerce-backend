package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.dtos.fake_store.FakeStoreProductDto;
import com.ecommerce.product_service.models.Category;
import com.ecommerce.product_service.models.Product;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Stream;

@RestController
@RequestMapping("/products")
public class ProductController {

    @GetMapping("/{id}")
    public Product getProduct(@PathVariable int id) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://fakestoreapi.com/products/" + id;

        FakeStoreProductDto fakeStoreProductDto = restTemplate.getForObject(url, FakeStoreProductDto.class);

        return prepareProduct(fakeStoreProductDto);
    }


    @GetMapping({"", "/"})
    public List<Product> getAllProducts() {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://fakestoreapi.com/products";

        FakeStoreProductDto[] fakeStoreProductDtos = restTemplate.getForObject(url, FakeStoreProductDto[].class);

        assert fakeStoreProductDtos != null;
        return Stream.of(fakeStoreProductDtos)
                .map(this::prepareProduct)
                .toList();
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

    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://fakestoreapi.com/products/";
        FakeStoreProductDto fakeStoreProductDto = new FakeStoreProductDto();
        fakeStoreProductDto.setTitle(product.getTitle());
        fakeStoreProductDto.setDescription(product.getDescription());
        fakeStoreProductDto.setPrice(product.getPrice());
        fakeStoreProductDto.setImageUrl(product.getImageUrl());
        fakeStoreProductDto.setCategory(product.getCategory().getCategoryName());
        fakeStoreProductDto = restTemplate.postForObject(url, fakeStoreProductDto, FakeStoreProductDto.class);

        return prepareProduct(fakeStoreProductDto);

    }

    @PatchMapping("/{id}")
    public Product updateProduct(@PathVariable int id, @RequestBody Product product) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://fakestoreapi.com/products/" + id;
        FakeStoreProductDto fakeStoreProductDto = new FakeStoreProductDto();
        fakeStoreProductDto.setId(id);
        fakeStoreProductDto.setTitle(product.getTitle());
        fakeStoreProductDto.setDescription(product.getDescription());
        fakeStoreProductDto.setPrice(product.getPrice());
        fakeStoreProductDto.setImageUrl(product.getImageUrl());
        fakeStoreProductDto.setCategory(product.getCategory().getCategoryName());

//        fakeStoreProductDto = restTemplate.patchForObject (url, fakeStoreProductDto, FakeStoreProductDto.class);
        fakeStoreProductDto = restTemplate.patchForObject (url, fakeStoreProductDto, FakeStoreProductDto.class, id);

        return prepareProduct(fakeStoreProductDto);
    }

    @PutMapping("/{id}")
    public Product replaceProduct(@PathVariable int id, @RequestBody Product product) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://fakestoreapi.com/products/" + id;
        FakeStoreProductDto fakeStoreProductDto = new FakeStoreProductDto();
        fakeStoreProductDto.setId(id);
        fakeStoreProductDto.setTitle(product.getTitle());
        fakeStoreProductDto.setDescription(product.getDescription());
        fakeStoreProductDto.setPrice(product.getPrice());
        fakeStoreProductDto.setImageUrl(product.getImageUrl());
        fakeStoreProductDto.setCategory(product.getCategory().getCategoryName());

//        fakeStoreProductDto = restTemplate.put(url, fakeStoreProductDto, FakeStoreProductDto.class);
        fakeStoreProductDto = restTemplate.exchange(url, HttpMethod.PUT,
                new HttpEntity<>(fakeStoreProductDto), FakeStoreProductDto.class).getBody();
        return prepareProduct(fakeStoreProductDto);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable int id) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://fakestoreapi.com/products/" + id;
        restTemplate.delete(url);
    }


}
