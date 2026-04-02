package com.enterprise.ecommerce.gateway;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiGatewayServiceTests {

    private final ApiGatewayService service = new ApiGatewayService();

    @Test
    void getRoutedServicesReturnsExpectedServices() {
        List<String> routes = service.getRoutedServices();

        assertEquals(9, routes.size());
        assertTrue(routes.contains("account-service"));
        assertTrue(routes.contains("product-service"));
        assertTrue(routes.contains("fraud-service"));
    }

    @Test
    void getGatewayMetadataContainsExpectedFields() {
        Map<String, Object> metadata = service.getGatewayMetadata();

        assertEquals("api-gateway", metadata.get("service"));
        assertEquals("UP", metadata.get("status"));
        assertEquals("redis", metadata.get("rateLimiting"));
        assertEquals("auth0-oidc-login + jwt-resource-server", metadata.get("security"));
    }
}
