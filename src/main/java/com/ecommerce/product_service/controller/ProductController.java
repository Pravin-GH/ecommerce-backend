package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.models.Product;
import com.ecommerce.product_service.services.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/products")
public class ProductController {
//    private final RestTemplate restTemplate;
//    private String url = "https://fakestoreapi.com/products/";
    private final ProductService productService;


//    public ProductController(RestTemplate restTemplate) {
//        this.restTemplate = restTemplate;
//    }

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable int id) {
        return new ResponseEntity<>(productService.getProductById(id), OK);
    }


    @GetMapping({"", "/"})
    public ResponseEntity<List<Product>> getAllProducts() {
        return new ResponseEntity<>(productService.getAllProducts(), OK);
    }

    @PostMapping({"", "/"})
    public ResponseEntity<Product> addProduct(@RequestBody Product product) {
        return new ResponseEntity<>(productService.createProduct(product), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable int id, @RequestBody Product product) {
        return new ResponseEntity<>(productService.updateProduct(id, product), OK);
    }

    @PutMapping("/{id}")
    public Product replaceProduct(@PathVariable int id, @RequestBody Product product) {
        return productService.replaceProduct(id, product);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable int id) {
        productService.deleteProduct(id);
    }

/*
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
*/

}
