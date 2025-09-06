package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.dtos.ProductReqDto;
import com.ecommerce.product_service.dtos.ProductResDto;
import com.ecommerce.product_service.exceptions.CategoryNotFoundException;
import com.ecommerce.product_service.exceptions.InvalidCategoryDetailsException;
import com.ecommerce.product_service.exceptions.InvalidProductDetailsException;
import com.ecommerce.product_service.exceptions.ProductNotFoundException;
import com.ecommerce.product_service.models.Category;
import com.ecommerce.product_service.models.Product;
import com.ecommerce.product_service.repositories.ProductRepository;
import com.ecommerce.product_service.services.self_product_service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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


    @GetMapping({"/cat/{catid}", "/cat/{catid}/"})
    public ResponseEntity<Page<Product>> getProductsByCategory(
            @PathVariable("catid") Long categoryId,
            @RequestParam(name = "page", defaultValue = "0") int pageNo,
            @RequestParam(name = "sort", defaultValue = "title") String sortField,
            @RequestParam(name = "dir", defaultValue = "asc") String sortDir,
            @RequestParam(name = "size", defaultValue = "5") int size) throws CategoryNotFoundException,
            ProductNotFoundException {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortField).ascending() : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(pageNo, size, sort);
        Page<Product> products = productService.findProductsByCategoryId(categoryId, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping({"/cat/{catid}/{searchKeyword}", "/cat/{catid}/{searchKeyword}/"})
    public ResponseEntity<Page<Product>> getProductsByCategory(
            @PathVariable("catid") Long categoryId,
            @PathVariable("searchKeyword") String searchKeyword,
            @RequestParam(name = "field", defaultValue = "title") String sortField,
            @RequestParam(name = "page", defaultValue = "0") int pageNo,
            @RequestParam(name = "dir", defaultValue = "dsc") String sortDir,
            @RequestParam(name = "size", defaultValue = "5") int size) throws CategoryNotFoundException,
            ProductNotFoundException {
        Pageable pageable = PageRequest.of(pageNo, size);
        Page<Product> products = productService.findProductsByCategoryIdAndSearchKeyword(categoryId, searchKeyword,
                sortField, sortDir, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/search/{searchKeyword}")
    public ResponseEntity<Page<Product>> searchProducts(
            @PathVariable("searchKeyword") String searchKeyword,
            @RequestParam(name = "field", defaultValue = "title") String sortField,
            @RequestParam(name = "page", defaultValue = "0") int pageNo,
            @RequestParam(name = "dir", defaultValue = "dsc") String sortDir,
            @RequestParam(name = "size", defaultValue = "5") int size) throws ProductNotFoundException {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortField).ascending() : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(pageNo, size, sort);
        Page<Product> products = productService.findProductsBySearchKey(null, searchKeyword,
                sortField, sortDir, pageable);
        return ResponseEntity.ok(products);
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
