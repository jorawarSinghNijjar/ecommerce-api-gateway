package com.enterprise.ecommerce.gateway;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ApiGatewayService {
    public List<String> getRoutedServices() {
        return List.of(
                "account-service",
                "product-service",
                "inventory-service",
                "order-service",
                "payment-service",
                "refund-service",
                "notification-service",
                "cart-service",
                "fraud-service"
        );
    }

    public Map<String, Object> getGatewayMetadata() {
        return Map.of(
                "service", "api-gateway",
                "status", "UP",
                "routedServices", getRoutedServices(),
            "security", "auth0-oidc-login + jwt-resource-server",
                "rateLimiting", "redis",
                "contractPath", "/contract/openapi.yaml"
        );
    }
}
