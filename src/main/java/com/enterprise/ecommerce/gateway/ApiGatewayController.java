package com.enterprise.ecommerce.gateway;

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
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

    @GetMapping("/my-profile")
    public Map<String, Object> me2(@AuthenticationPrincipal OidcUser user) {
        return Map.of(
                "userId", user.getSubject(),
                "email", user.getClaimAsString("email")
        );
    }
}
