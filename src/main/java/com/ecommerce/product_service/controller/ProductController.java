package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.dtos.ProductReqDto;
import com.ecommerce.product_service.dtos.ProductResDto;
import com.ecommerce.product_service.exceptions.CategoryNotFoundException;
import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.exceptions.InvalidProductDetailsException;
import com.ecommerce.product_service.exceptions.ProductNotFoundException;
import com.ecommerce.product_service.models.Category;
import com.ecommerce.product_service.models.Product;
import com.ecommerce.product_service.services.ProductService;
import org.springframework.beans.factory.annotation.Qualifier;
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
    private Product product;


//    public ProductController(RestTemplate restTemplate) {
//        this.restTemplate = restTemplate;
//    }

//    public ProductController(@Qualifier("fakeStoreProductService") ProductService productService) {
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResDto> getProduct(@PathVariable int id) throws ProductNotFoundException {
        product = productService.getProductById(id);
        return new ResponseEntity<>(prepareProductRes(product), OK);
    }


    @GetMapping({"", "/"})
    public ResponseEntity<List<ProductResDto>> getAllProducts() throws ProductNotFoundException {
        List<Product> allProducts = productService.getAllProducts();
//        List<ProductResDto> productResDtoList = prepareProductListRes(allProducts);
        return new ResponseEntity<>(prepareProductListRes(allProducts), OK);
    }


    @PostMapping({"", "/"})
    public ResponseEntity<ProductResDto> addProduct(@RequestBody ProductReqDto productReqDto) throws InvalidProductDetailsException, InvalidCategoryDetailsException, ProductNotFoundException, CategoryNotFoundException {
//        product = prepareProductReq(productReqDto);
        prepareProductReq(productReqDto);
        product = productService.createProduct(product);
        return new ResponseEntity<>(prepareProductRes(product), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductResDto> updateProduct(@PathVariable int id, @RequestBody ProductReqDto productReqDto) throws InvalidProductDetailsException, CategoryNotFoundException, ProductNotFoundException, InvalidCategoryDetailsException {
        prepareProductReq(productReqDto);
        product = productService.updateProduct(id, product);
        return new ResponseEntity<>(prepareProductRes(product), ACCEPTED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResDto> replaceProduct(@PathVariable int id, @RequestBody ProductReqDto productReqDto) throws InvalidProductDetailsException, CategoryNotFoundException, ProductNotFoundException, InvalidCategoryDetailsException {
        prepareProductReq(productReqDto);
        product = productService.replaceProduct(id, product);
        return new ResponseEntity<>(prepareProductRes(product), ACCEPTED);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable int id) throws ProductNotFoundException {
        productService.deleteProduct(id);
    }

    public void prepareProductReq(ProductReqDto productReqDto) {
//    public Product prepareProductReq(ProductReqDto productReqDto) {
//        Product product = new Product();
        product = new Product();
        if(productReqDto == null) throw new IllegalArgumentException("productReqDto cannot be null");

        product.setId(productReqDto.getId());
        product.setTitle(productReqDto.getTitle());
        product.setDescription(productReqDto.getDescription());
        product.setPrice(productReqDto.getPrice());
        product.setImageUrl(productReqDto.getImageUrl());

        Category category = new Category();
        category.setId(productReqDto.getCategoryId());
        category.setCategoryName(productReqDto.getCategoryName());
        product.setCategory(category);
    }


    public ProductResDto prepareProductRes(Product product) {
        if(product == null || product.getCategory() == null) {
            throw new IllegalArgumentException("Product or Category Not Found");
        }
        ProductResDto productResDto = new ProductResDto();
        productResDto.setId(product.getId());
        productResDto.setTitle(product.getTitle());
        productResDto.setDescription(product.getDescription());
        productResDto.setPrice(product.getPrice());
        productResDto.setImageUrl(product.getImageUrl());
        productResDto.setCategoryId(product.getCategory().getId());
        productResDto.setCategoryName(product.getCategory().getCategoryName());

        return productResDto;
    }

    private List<ProductResDto> prepareProductListRes(List<Product> allProducts) {
        return allProducts.stream()
                .map(this::prepareProductRes)
                .toList();
    }

}
