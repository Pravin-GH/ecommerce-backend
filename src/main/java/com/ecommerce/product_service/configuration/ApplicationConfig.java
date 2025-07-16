package com.ecommerce.product_service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ApplicationConfig {
    public static boolean createCategoryWithNewProduct = true;
    public static boolean createCategoryWithUpdateReplaceProduct = true;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    public static String getUrlPrefix() {
        return "https://fakestoreapi.com/products/";
    }
}
