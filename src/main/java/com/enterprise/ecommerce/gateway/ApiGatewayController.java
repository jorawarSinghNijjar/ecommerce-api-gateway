package com.enterprise.ecommerce.gateway;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gateway")
public class ApiGatewayController {
    private final ApiGatewayService apiGatewayService;

    public ApiGatewayController(ApiGatewayService apiGatewayService) {
        this.apiGatewayService = apiGatewayService;
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "API Gateway is running";
    }

    @GetMapping("/routes")
    public Map<String, Object> getRoutes() {
        return apiGatewayService.getGatewayMetadata();
    }
}
