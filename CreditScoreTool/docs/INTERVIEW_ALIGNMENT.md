# How this project maps to the interview guide

Use this when preparing. It shows where each statement in the guide lives in the code, and where the project differs, so you do not claim something the code does not do.

## Matches the guide

| Guide says | Where it is |
|---|---|
| Java 11, Spring Boot 2.5.4 | Parent `pom.xml` |
| Microservices: Data Collection, Credit Scoring, User Management, Report + Spring Cloud Gateway | the five service folders |
| Services call each other over REST; Kafka for real-time updates | `report-service/.../ScoringClient`; `data-collection-service` → Kafka → `credit-scoring-service` |
| MySQL for all services, Spring Data repositories, connection in application properties | each service's `application.yml`, `repository/` packages |
| Redis caching with `@Cacheable`, `@CachePut`, `@CacheEvict` and a config class | `credit-scoring-service/.../CreditScoringService`, `RedisCacheConfig` |
| Kafka partitioning, consumer groups | `KafkaTopicConfig` (3 partitions, keyed by userId), `FinancialDataListener` (group `credit-scoring-group`) |
| Alerts when the score changes beyond a threshold (email + in-app) | `CreditScoringService`, `NotificationService`, `EmailService` (threshold `app.alert.threshold`) |
| JavaMail via `JavaMailSender`, config in properties, called from registration | `user-service/.../EmailService`, `UserService.register` |
| Centralised exceptions with `@ControllerAdvice` and custom exceptions (`ExternalApiIntegrationException`, `UnauthorizedAccessException`, `ReportGenerationException`, `UserNotFoundException`, `CreditScoreNotFoundException`) | `common/.../exception/` |
| Mapping different external API formats in a dedicated service class | `data-collection-service/.../mapper/` |
| GDPR: masking with `@JsonSerialize(using = PartialMaskingSerializer.class)`, AES-256 | `common/.../PartialMaskingSerializer`, `AesEncryptor` |
| OAuth-style tokens, gateway checks them, RBAC | `JwtAuthenticationGatewayFilter`, `common/.../security/` |
| Log4j2 integration (exclude default logging, add Log4j2, config, inject logger) | POMs (`spring-boot-starter-log4j2` + exclusions), `log4j2-spring.xml` |
| Splunk HTTP Event Collector appender | `log4j2-splunk.xml` |
| Async report generation, PDF and HTML, Redis for frequently used data | `report-service` (`@Async`, `ReportBuilder`), scoring cache |
| JUnit + Mockito | `src/test` in each module |
| Jenkins + Maven + Docker pipeline | `Jenkinsfile`, `Dockerfile` |
| Java 11 migration: `javax.xml.bind` removed | JWT uses jjwt 0.11.5, which does not need JAXB |

## Differences: answer accordingly
1. **OAuth / `TokenRelayGatewayFilterFactory`.** The guide describes OAuth with the gateway's token relay filter. This project has no external OAuth server. The user-service issues its own **JWTs**, and a custom gateway filter validates the token and passes it on. Describe it as "JWT-based authentication validated at the gateway".
2. **Splunk.** The guide mentions a Java configuration class. Here Splunk is configured in `log4j2-splunk.xml` (an `Http` appender), switched on with an environment variable.
3. **Scoring algorithm.** The guide says another team handled ML models. Here the scoring is a rule-based Java model (`ScoreCalculator`). Do not claim scikit-learn.
4. **External APIs** are simulated by the mappers. There are no real bureau integrations.
5. **Properties files.** Everything is `application.yml`, as in the guide.
6. **Report notifications.** The guide says users are notified when a report completes, and that results are paginated. Here the UI polls the status, and there is no pagination.
7. **Encryption.** AES-256 is applied to stored raw payloads. TLS and MySQL encryption at rest are not configured in this repo.
8. **Kubernetes, blue-green deployment, auto-scaling, SonarQube 80% gate.** The repo contains a Jenkinsfile and Dockerfile only. There are no Kubernetes manifests, and JaCoCo produces a report but does not enforce 80%. Current test coverage is lower than that.
9. **The "concurrent scoring" test** from the guide is not in the repo.
10. **Agile, Git Flow, sprints.** These are process answers, not code.
11. **Company and team details** in the guide (a specific bank, other teams) cannot be backed up by this repository. Present it as a project you built and be ready to walk through the code.
