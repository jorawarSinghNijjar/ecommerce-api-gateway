package com.enterprise.ecommerce.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewayAuthControllerTests {

    private final GatewayAuthController controller = new GatewayAuthController();

    @Test
    void loginRedirectsToAuth0AuthorizationPath() {
        ResponseEntity<Void> response = controller.login();

        assertEquals(HttpStatus.FOUND, response.getStatusCode());
        assertEquals("/oauth2/authorization/auth0", response.getHeaders().getLocation().toString());
    }

    @Test
    void logoutRedirectsToLogoutPath() {
        ResponseEntity<Void> response = controller.logout();

        assertEquals(HttpStatus.FOUND, response.getStatusCode());
        assertEquals("/logout", response.getHeaders().getFirst(HttpHeaders.LOCATION));
    }

    @Test
    void currentUserReturnsUnauthenticatedWhenAuthenticationMissing() {
        Map<String, Object> response = controller.currentUser(null);

        assertEquals(false, response.get("authenticated"));
    }

    @Test
    void currentUserReturnsJwtClaimsWhenJwtAuthenticationTokenIsProvided() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .claim("sub", "user-123")
                .claim("scope", "read write")
                .build();
        TestingAuthenticationToken auth = new TestingAuthenticationToken(jwt, null);
        auth.setAuthenticated(true);

        Map<String, Object> response = controller.currentUser(auth);

        assertEquals(true, response.get("authenticated"));
        assertEquals("user-123", response.get("subject"));
        assertEquals("jwt", response.get("authenticationType"));
        assertTrue(((Map<?, ?>) response.get("claims")).containsKey("scope"));
    }

    @Test
    void currentUserReturnsOidcAttributesForOAuthPrincipal() {
        DefaultOAuth2AuthenticatedPrincipal principal =
                new DefaultOAuth2AuthenticatedPrincipal("oidc-user", Map.of("email", "oidc@example.com"), List.of());
        TestingAuthenticationToken auth = new TestingAuthenticationToken(principal, null);
        auth.setAuthenticated(true);

        Map<String, Object> response = controller.currentUser(auth);

        assertEquals(true, response.get("authenticated"));
        assertEquals("oidc-user", response.get("subject"));
        assertEquals("oidc", response.get("authenticationType"));
        assertEquals("oidc@example.com", ((Map<?, ?>) response.get("claims")).get("email"));
    }
}
