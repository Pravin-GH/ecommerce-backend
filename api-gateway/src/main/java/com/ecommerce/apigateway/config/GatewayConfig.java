package com.ecommerce.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("order-service-route", r ->
                r.path("/orders/**", "/ORDERS/**")
//                 .filters(f -> f.rewritePath("/api/orders/(?<segment>.*)", "/${segment}"))
                 .uri("lb://ORDER-SERVICE")
            )
            .route("payment-service-route", r ->
                r.path("/payment/**", "/PAYMENT/**")
//                 .filters(f -> f.rewritePath("/api/payments/(?<segment>.*)", "/${segment}"))
                 .uri("lb://PAYMENT-SERVICE")
            )
            .route("product-service-route", r ->
                r.path("/products/**", "/PRODUCTS/**")
//                 .filters(f -> f.rewritePath("/api/products/(?<segment>.*)", "/${segment}"))
                 .uri("lb://PRODUCT-SERVICE")
            )
            .route("category-service-route", r ->
                            r.path("/category/**", "/category/**")
//                 .filters(f -> f.rewritePath("/api/products/(?<segment>.*)", "/${segment}"))
                                    .uri("lb://PRODUCT-SERVICE")
            )
            .route("user-service-route", r ->
                r.path("/users/**", "/USERS/**")
//                 .filters(f -> f.rewritePath("/api/users/(?<segment>.*)", "/${segment}"))
                 .uri("lb://USER-SERVICE")
            )
            .route("user-service-route", r ->
                            r.path("/ref/**", "/REF/**")
//                 .filters(f -> f.rewritePath("/api/users/(?<segment>.*)", "/${segment}"))
                                    .uri("lb://USER-SERVICE")
            )
            .build();
    }
}
