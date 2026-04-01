package com.enterprise.ecommerce.gateway;

import org.springframework.context.annotation.Configuration;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Primary;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

@Configuration
public class ApiGatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            // Product Service
            .route("product_route", r -> r.path("/api/products/**")
                .filters(f -> f.tokenRelay().requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))
                .uri("lb://product-service"))
            // Order Service
            .route("order_route", r -> r.path("/api/orders/**")
                .filters(f -> f.tokenRelay().requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))
                .uri("lb://order-service"))
            // Cart Service
            .route("cart_route", r -> r.path("/api/cart/**")
                .filters(f -> f.tokenRelay().requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))
                .uri("lb://cart-service"))
            // Payment Service
            .route("payment_route", r -> r.path("/api/payments/**")
                .filters(f -> f.tokenRelay().requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))
                .uri("lb://payment-service"))
            // Notification Service
            .route("notification_route", r -> r.path("/api/notifications/**")
                .filters(f -> f.tokenRelay().requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))
                .uri("lb://notification-service"))
            // Inventory Service
            .route("inventory_route", r -> r.path("/api/inventory/**")
                .filters(f -> f.tokenRelay().requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))
                .uri("lb://inventory-service"))
            // Fraud Service
            .route("fraud_route", r -> r.path("/api/fraud/**")
                .filters(f -> f.tokenRelay().requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))
                .uri("lb://fraud-service"))
            // Refund Service
            .route("refund_route", r -> r.path("/api/refunds/**")
                .filters(f -> f.tokenRelay().requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))
                .uri("lb://refund-service"))
            // Account Service
            .route("account_route", r -> r.path("/api/accounts/**")
                .filters(f -> f.tokenRelay().requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))
                .uri("lb://account-service"))
            .build();
    }

    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> Mono.just(exchange.getRequest().getRemoteAddress().getAddress().getHostAddress());
    }

    @Bean
    public org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter redisRateLimiter() {
        // 10 requests per second, burst capacity 20
        return new org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter(10, 20);
    }

    @Bean
    public WebExceptionHandler globalExceptionHandler() {
        return (exchange, ex) -> {
            if (ex instanceof ResponseStatusException) {
                exchange.getResponse().setStatusCode(((ResponseStatusException) ex).getStatusCode());
            } else {
                exchange.getResponse().setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            }
            return exchange.getResponse().setComplete();
        };
    }

    @Bean
    @Primary
    public MethodValidationPostProcessor methodValidationPostProcessor() {
        return new MethodValidationPostProcessor();
    }
}
