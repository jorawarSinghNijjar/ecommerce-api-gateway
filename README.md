# API Gateway

The API gateway is the main ingress layer for the platform. It centralizes routing, Auth0 or Okta-backed OIDC login, JWT validation, token relay, rate limiting, and gateway-level resilience concerns before requests reach the backend services.

## Responsibilities

- route registration for product, order, cart, payment, notification, inventory, fraud, refund, and account services
- Auth0 or Okta-backed OIDC login at the edge
- JWT resource-server validation for forwarded bearer tokens
- token relay for authenticated downstream service calls
- Redis-backed request rate limiting
- global exception handling for gateway responses
- OpenAPI contract starter in `src/main/resources/contract/openapi.yaml`

## Main Business Flows

- accept client traffic as the default platform entry point
- authenticate browser and API requests before they reach domain services
- expose a small gateway-specific operational surface for health and route inspection
- enforce cross-cutting protections such as rate limiting and resilience behavior

## Key Endpoints

- `GET /api/gateway/health`
- `GET /api/gateway/routes`
- `GET /api/auth/login`
- `GET /api/auth/logout`
- `GET /api/auth/me`
- routed backend paths such as:
- `GET /api/products`
- `POST /api/orders`
- `GET /api/cart`
- `POST /api/payments`
- `POST /api/notifications/send`
- `POST /api/fraud/check`

## Key Implementation Notes

- route configuration lives in `ApiGatewayConfig.java`
- security rules live in `GatewaySecurityConfig.java`
- the gateway uses Spring Cloud Gateway plus Resilience4j
- rate limiting depends on reactive Redis support
- authenticated route forwarding uses Spring Cloud Gateway token relay
- profile-specific config exists for `dev`, `qa`, `staging`, and `prod`
- OpenTelemetry tracing is enabled here and exported through the configured OTLP endpoint

## Auth0 Or Okta Configuration

Set these variables when enabling browser login through Auth0 or Okta-hosted Auth0:

- `AUTH0_ENABLED=true`
- `AUTH0_ISSUER_URI=https://<tenant-domain>/`
- `AUTH0_JWK_SET_URI=https://<tenant-domain>/.well-known/jwks.json`
- `AUTH0_CLIENT_ID=<web-app-client-id>`
- `AUTH0_CLIENT_SECRET=<web-app-client-secret>`

When `AUTH0_ENABLED=true`, the gateway exposes OIDC login at `/api/auth/login` and relays the acquired access token to downstream services.

## Local Run

From this service repository root:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

From the current `app` workspace root:

```bash
mvn -f BE/ecommerce-api-gateway/pom.xml spring-boot:run -Dspring-boot.run.profiles=dev
```

The gateway can start locally, but local routed backend traffic is not fully wired yet. See [../../docs/LOCAL_DEVELOPMENT.md](../../docs/LOCAL_DEVELOPMENT.md) and [../ecommerce-platform-infra/docs/operations/runbooks/local-development.md](../ecommerce-platform-infra/docs/operations/runbooks/local-development.md).


## Build And Package

From this service repository root:

```bash
mvn clean package
java -jar target/api-gateway-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

From the current `app` workspace root:

```bash
mvn -f BE/ecommerce-api-gateway/pom.xml clean package
```

## Validated Test Command

From this service repository root:

```bash
mvn test
```

From the current `app` workspace root:

```bash
mvn -f BE/ecommerce-api-gateway/pom.xml test
```

This module is also part of the full root validation chain for `dev`, `qa`, `staging`, and `prod`.

## Security And Automation

- security scan workflow: `.github/workflows/security-scan.yml`
- dependabot config: `.github/dependabot.yml`
- secrets should stay external to the repo and be injected through environment variables or a secret manager

## Related Docs

- [../../docs/GATEWAY_AUTH_FLOW.md](../../docs/GATEWAY_AUTH_FLOW.md)
- [../ecommerce-platform-infra/docs/security/README.md](../ecommerce-platform-infra/docs/security/README.md)
- [../ecommerce-platform-infra/monitoring/opentelemetry.md](../ecommerce-platform-infra/monitoring/opentelemetry.md)
