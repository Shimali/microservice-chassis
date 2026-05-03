# microservice-chassis

> Opinionated Spring Boot 3 microservice template.  
> Clone this, rename the package, and have a production-ready service in minutes.

## What's included out of the box

| Feature | Implementation |
|---------|---------------|
| Security | OAuth2 / OIDC JWT resource server (works with Keycloak, Auth0, Cognito, Azure AD) |
| API docs | OpenAPI 3 / Swagger UI auto-generated |
| Distributed tracing | Correlation ID filter — propagated via `X-Correlation-ID` header + MDC |
| Structured logging | JSON log format ready for Splunk / AWS CloudWatch |
| Health checks | Spring Actuator (`/actuator/health`, `/actuator/metrics`) |
| Error handling | RFC 7807 Problem Details format |
| Database | JPA / Hibernate + Liquibase migrations |
| Virtual threads | Enabled via Spring Boot 3.2+ one-liner |
| CI/CD | Jenkins pipeline → Docker → AWS ECS |

## Getting started

```bash
# 1. Clone the template
git clone https://github.com/Shimali/microservice-chassis my-new-service
cd my-new-service

# 2. Rename the base package
find src -name "*.java" -exec sed -i 's/com.shimali.chassis/com.mycompany.myservice/g' {} +

# 3. Update application name in application.yml
# 4. Configure your OIDC issuer URI

# 5. Run
./mvnw spring-boot:run
```

## Security setup

The service expects a JWT bearer token on all endpoints except:
- `/actuator/health`
- `/actuator/info`
- `/api-docs/**`
- `/swagger-ui/**`

Configure your OIDC provider:
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://your-auth-server/realms/your-realm
```

## Correlation ID tracing

Every request gets a `correlationId` automatically. It appears in every log line and is echoed back in the `X-Correlation-ID` response header.

In Splunk:
```
index=prod service=order-service correlationId="abc-123"
```
→ Instantly see every log line for that request, across all services.

## CI/CD Pipeline

The `Jenkinsfile` provides a full pipeline:
1. `Test` — runs all tests
2. `Build` — packages the JAR
3. `Docker Build & Push` — builds image, pushes to AWS ECR
4. `Deploy to ECS (Staging)` — auto-deploys `main` branch
5. `Deploy to ECS (Production)` — gated with manual approval for `release/*` branches

Required Jenkins environment variables:
- `AWS_ACCOUNT_ID`
- `AWS_REGION`

## Project structure

```
src/main/java/com/shimali/chassis/
├── config/
│   └── SecurityConfig.java      # OAuth2 / OIDC JWT resource server
├── filter/
│   └── CorrelationIdFilter.java # Distributed tracing
├── exception/
│   ├── GlobalExceptionHandler.java  # RFC 7807 Problem Details
│   └── ResourceNotFoundException.java
└── health/
    └── CustomHealthIndicator.java   # Extend for custom health checks
```
