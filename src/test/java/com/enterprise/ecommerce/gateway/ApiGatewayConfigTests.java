package com.enterprise.ecommerce.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApiGatewayConfigTests {

    private final ApiGatewayConfig config = new ApiGatewayConfig();

    @Test
    void userKeyResolverUsesRemoteAddress() {
        KeyResolver resolver = config.userKeyResolver();
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/products")
                .remoteAddress(new java.net.InetSocketAddress("127.0.0.1", 8080))
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        String key = resolver.resolve(exchange).block();

        assertEquals("127.0.0.1", key);
    }

    @Test
    void redisRateLimiterHasExpectedConfiguration() {
        var rateLimiter = config.redisRateLimiter();

        assertNotNull(rateLimiter);
        assertEquals("RedisRateLimiter", rateLimiter.getClass().getSimpleName());
    }

    @Test
    void methodValidationPostProcessorIsCreated() {
        MethodValidationPostProcessor processor = config.methodValidationPostProcessor();

        assertNotNull(processor);
    }

    @Test
    void globalExceptionHandlerSetsResponseStatusFromResponseStatusException() {
        WebExceptionHandler handler = config.globalExceptionHandler();
        ServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/").build());

        Mono<Void> result = handler.handle(exchange, new ResponseStatusException(HttpStatus.BAD_REQUEST, "bad request"));
        result.block();

        assertEquals(HttpStatus.BAD_REQUEST, exchange.getResponse().getStatusCode());
    }

    @Test
    void globalExceptionHandlerUsesInternalServerErrorForGenericException() {
        WebExceptionHandler handler = config.globalExceptionHandler();
        ServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/").build());

        Mono<Void> result = handler.handle(exchange, new RuntimeException("boom"));
        result.block();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exchange.getResponse().getStatusCode());
    }
}
