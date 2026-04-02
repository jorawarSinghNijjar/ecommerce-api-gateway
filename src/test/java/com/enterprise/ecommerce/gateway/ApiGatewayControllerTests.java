package com.enterprise.ecommerce.gateway;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiGatewayControllerTests {

    @Test
    void healthCheckReturnsRunningMessage() {
        ApiGatewayController controller = new ApiGatewayController(new ApiGatewayService());

        assertEquals("API Gateway is running", controller.healthCheck());
    }

    @Test
    void getRoutesReturnsGatewayMetadata() {
        ApiGatewayController controller = new ApiGatewayController(new ApiGatewayService());

        Map<String, Object> routes = controller.getRoutes();

        assertEquals("api-gateway", routes.get("service"));
        assertEquals("UP", routes.get("status"));
    }
}
