package com.enterprise.ecommerce.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.config.import=optional:classpath:/dynatrace.properties,optional:classpath:/security-config.yml,optional:classpath:/cloud-config.yml",
    "logging.config=classpath:logback-test.xml",
        "server.ssl.enabled=false",
        "auth.identity.auth0.enabled=true",
        "auth.identity.auth0.base-url=https://example.test",
        "spring.security.oauth2.client.provider.auth0.authorization-uri=https://example.test/authorize",
        "spring.security.oauth2.client.provider.auth0.token-uri=https://example.test/oauth/token",
        "spring.security.oauth2.client.provider.auth0.user-info-uri=https://example.test/userinfo",
        "spring.security.oauth2.client.provider.auth0.user-name-attribute=sub",
        "spring.security.oauth2.client.registration.auth0.client-id=test-client",
        "spring.security.oauth2.client.registration.auth0.client-secret=test-secret",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=https://example.test/issuer",
    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=https://example.test/jwks"
})
class ApiGatewayApplicationTests {
    @Test
    void contextLoads() {
    }
}
