package com.enterprise.ecommerce.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.web.server.WebFilterExchange;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewaySecurityConfigTests {

    @Test
    void auth0LogoutSuccessHandlerBuildsExpectedRedirectLocation() {
        GatewaySecurityConfig config = new GatewaySecurityConfig();
        ReflectionTestUtils.setField(config, "auth0BaseUrl", "https://tenant.example.com");
        ReflectionTestUtils.setField(config, "auth0ClientId", "client-123");

        ServerLogoutSuccessHandler handler = config.auth0LogoutSuccessHandler();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("http://localhost:8080/api/auth/logout").build());
    WebFilterChain chain = webExchange -> Mono.empty();

    handler.onLogoutSuccess(new WebFilterExchange(exchange, chain), null).block();

        assertEquals(HttpStatus.FOUND, exchange.getResponse().getStatusCode());
        String location = exchange.getResponse().getHeaders().getFirst(HttpHeaders.LOCATION);
        assertNotNull(location);
        assertTrue(location.contains("/v2/logout"));
        assertTrue(location.contains("client_id=client-123"));
        assertTrue(location.contains("returnTo=http://localhost:8080/"));
    }
}
