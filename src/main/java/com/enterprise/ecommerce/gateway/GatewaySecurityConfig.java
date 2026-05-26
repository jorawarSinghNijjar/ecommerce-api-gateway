package com.enterprise.ecommerce.gateway;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;
import org.springframework.web.util.UriComponentsBuilder;

@Configuration
@EnableWebFluxSecurity
public class GatewaySecurityConfig {

    @Value("${auth.identity.auth0.enabled:false}")
    private boolean auth0Enabled;

    @Value("${auth.identity.auth0.base-url:https://example.invalid}")
    private String auth0BaseUrl;

    @Value("${spring.security.oauth2.client.registration.auth0.client-id:gateway-client}")
    private String auth0ClientId;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        // ECA-59: CORS Configuration for authenticated requests
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:4200"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(
            ServerHttpSecurity http,
            ObjectProvider<ServerLogoutSuccessHandler> logoutSuccessHandlerProvider,
            CorsConfigurationSource corsConfigurationSource) {
        ServerHttpSecurity security = http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/", "/actuator/**", "/api/auth/**", "/oauth2/**", "/login/**", "/logout", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .anyExchange().authenticated());

        if (auth0Enabled) {
            security.oauth2Login(Customizer.withDefaults())
                    .oauth2Client(Customizer.withDefaults())
                    .logout(logout -> {
                        ServerLogoutSuccessHandler logoutSuccessHandler = logoutSuccessHandlerProvider.getIfAvailable();
                        if (logoutSuccessHandler != null) {
                            logout.logoutSuccessHandler(logoutSuccessHandler);
                        }
                    });
        }

        return security
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }

    @Bean
    @ConditionalOnProperty(prefix = "auth.identity.auth0", name = "enabled", havingValue = "true")
    public ServerLogoutSuccessHandler auth0LogoutSuccessHandler() {
        return (exchange, authentication) -> {
            String requestBaseUrl = UriComponentsBuilder.fromUri(exchange.getExchange().getRequest().getURI())
                    .replacePath("/")
                    .replaceQuery(null)
                    .fragment(null)
                    .build()
                    .toUriString();

            exchange.getExchange().getResponse().setStatusCode(HttpStatus.FOUND);
            exchange.getExchange().getResponse().getHeaders().setLocation(
                    UriComponentsBuilder.fromUriString(auth0BaseUrl)
                            .path("/v2/logout")
                            .queryParam("client_id", auth0ClientId)
                            .queryParam("returnTo", requestBaseUrl)
                            .build(true)
                            .toUri());
            return exchange.getExchange().getResponse().setComplete();
        };
    }
}
