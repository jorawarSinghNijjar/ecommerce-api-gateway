package com.enterprise.ecommerce.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.config.import=optional:classpath:/dynatrace.properties,optional:classpath:/security-config.yml,optional:classpath:/cloud-config.yml",
        "logging.config=classpath:logback-test.xml",
        "server.ssl.enabled=false",
        "auth.identity.auth0.enabled=false",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=https://example.test/issuer",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=https://example.test/jwks"
})
class ApiGatewayRoutesTest {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void customRoutesContainAllServiceRouteIds() {
        List<String> ids = routeLocator.getRoutes().map(route -> route.getId()).collectList().block();

        assertTrue(ids.contains("product_route"));
        assertTrue(ids.contains("order_route"));
        assertTrue(ids.contains("cart_route"));
        assertTrue(ids.contains("payment_route"));
        assertTrue(ids.contains("notification_route"));
        assertTrue(ids.contains("inventory_route"));
        assertTrue(ids.contains("fraud_route"));
        assertTrue(ids.contains("refund_route"));
        assertTrue(ids.contains("account_route"));
    }
}
