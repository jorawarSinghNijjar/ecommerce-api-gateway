package com.enterprise.ecommerce.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class GatewayAuthController {

    @PostMapping("/signup")
    public ResponseEntity<String> signUp(){
        return ResponseEntity.ok("Sign up success");
    }

    @GetMapping("/login")
    public ResponseEntity<Void> login() {
        log.info("User trying to login...");
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("/oauth2/authorization/auth0"))
                .build();
    }

    @GetMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, "/logout")
                .build();
    }

    @GetMapping("/me")
    public Map<String, Object> currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Map.of("authenticated", false);
        }

        Object principal = authentication.getPrincipal();
        Map<String, Object> claims = Map.of();
        String subject = authentication.getName();
        String authType = authentication.getClass().getSimpleName();

        if (principal instanceof Jwt jwt) {
            claims = jwt.getClaims();
            subject = jwt.getSubject();
            authType = "jwt";
        } else if (authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            claims = jwtAuthenticationToken.getToken().getClaims();
            subject = jwtAuthenticationToken.getToken().getSubject();
            authType = "jwt";
        } else if (principal instanceof OAuth2AuthenticatedPrincipal oauth2Principal) {
            claims = oauth2Principal.getAttributes();
            subject = oauth2Principal.getName();
            authType = "oidc";
        }

        return Map.of(
                "authenticated", true,
                "subject", subject,
                "authenticationType", authType,
                "authorities", authentication.getAuthorities().stream().map(Object::toString).toList(),
                "claims", claims);
    }
}
