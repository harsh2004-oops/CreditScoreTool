# Credit Score Analysis Tool

A **Java 11 / Spring Boot 2.5.4 microservices** application that collects financial data, calculates credit scores in real time, alerts customers when their score changes, and produces credit reports. It comes with a **React** dashboard.

## Architecture

```
                        ┌───────────────────────┐
  React app ──────────▶ │  api-gateway :8080     │  JWT check · routing · CORS
  (:5173)               └───┬─────┬─────┬─────┬──┘
                            │     │     │     │
          ┌─────────────────┘     │     │     └──────────────────┐
          ▼                       ▼     ▼                        ▼
 ┌────────────────┐   ┌────────────────────┐  ┌────────────────────┐  ┌────────────────┐
 │ user-service   │   │ data-collection    │  │ credit-scoring     │  │ report-service │
 │ :8081          │   │ service :8083      │  │ service :8082      │  │ :8084          │
 │ register/login │   │ map + encrypt data │  │ score · cache ·    │  │ async PDF/HTML │
 │ JWT · RBAC     │   │ publish to Kafka   │  │ alerts             │  │ reports        │
 └───────┬────────┘   └─────────┬──────────┘  └──┬──────┬──────┬───┘  └───────┬────────┘
         │                      │ Kafka topic    │      │      │ SMTP         │ REST (token relayed)
         │                      └──financial-data-events─▶     │              └─────▶ credit-scoring
         ▼                                                     ▼
      MySQL (one schema: creditscore)                Redis (score cache)    MailHog (dev SMTP)
```

| Module | Port | Responsibility |
|---|---|---|
| `api-gateway` | 8080 | Spring Cloud Gateway. Validates the JWT, relays it downstream, routes `/api/**`, handles CORS |
| `user-service` | 8081 | Registration, login, JWT issuing, roles (`CUSTOMER`, `OFFICER`), welcome email (JavaMail) |
| `credit-scoring-service` | 8082 | Kafka consumer → score calculation → MySQL, Redis cache (`@Cacheable/@CachePut/@CacheEvict`), threshold alerts (in-app + email) |
| `data-collection-service` | 8083 | Accepts data from several source formats, normalises it, stores it AES-256 encrypted, publishes to Kafka |
| `report-service` | 8084 | Generates PDF/HTML reports asynchronously (`@Async`) |
| `common` | – | Shared JWT, security config, custom exceptions + `@RestControllerAdvice`, masking serializer, AES encryption, events |
| `frontend` | 5173 | React + Vite dashboard |

## Requirements
- **JDK 11** (JDK 17 also works; Spring Boot 2.5.4 does **not** run on JDK 21)
- Maven 3.8+
- Node 18+
- Docker (for MySQL, Redis, Kafka and MailHog)

## Run it

```bash
# 1. Infrastructure: MySQL, Redis, Kafka, MailHog
docker compose up -d

# 2. Build all services (runs the unit tests)
mvn clean install

# 3. Start the services, each in its own terminal, from the project root
mvn -pl user-service            spring-boot:run
mvn -pl credit-scoring-service  spring-boot:run
mvn -pl data-collection-service spring-boot:run
mvn -pl report-service          spring-boot:run
mvn -pl api-gateway             spring-boot:run

# 4. Frontend
cd frontend
npm install
npm run dev          # http://localhost:5173
```

### Try it
1. Open http://localhost:5173 and **register** (you are signed in automatically).
2. Press **Calculate score** with the sample values. The score appears within a couple of seconds (form → gateway → data-collection → Kafka → scoring → MySQL/Redis).
3. Change a few values (for example, raise "Credit currently used") and calculate again. A change of 20 points or more triggers an **alert**, shown in the dashboard and sent by email. Read the email at http://localhost:8025 (MailHog).
4. Use **Generate** under Reports to create a PDF or HTML report, then **Download**.
5. Log in as the seeded officer (`officer` / `Officer@123`). Officers can view any customer's data by ID. The password can be changed with `app.seed.officer-password`.

## API (all calls go through the gateway on :8080)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/users/register` | public | Register a customer |
| POST | `/api/users/login` | public | Returns a JWT |
| GET | `/api/users/me` | any user | Current user |
| POST | `/api/data/financial` | self / officer | Submit financial data (`MANUAL`, `BUREAU_A`, `BUREAU_B`) |
| GET | `/api/scores/{userId}/latest` | self / officer | Latest score (Redis → MySQL) |
| GET | `/api/scores/{userId}/history` | self / officer | Score history |
| GET | `/api/scores/{userId}/notifications` | self / officer | In-app alerts |
| PUT | `/api/scores/{userId}/notifications/read` | self / officer | Mark alerts as read |
| DELETE | `/api/scores/{userId}` | officer | Delete a user's scores (also evicts the cache) |
| POST | `/api/reports?userId=&format=PDF\|HTML` | self / officer | Start async report generation (202) |
| GET | `/api/reports?userId=` | self / officer | List reports |
| GET | `/api/reports/{id}/download` | owner / officer | Download a finished report |

Example with the Bureau A format (different field names and units are mapped to one internal model):

```bash
TOKEN=$(curl -s localhost:8080/api/users/login -H 'Content-Type: application/json' \
        -d '{"username":"alice","password":"Password1!"}' | jq -r .token)

curl -X POST localhost:8080/api/data/financial -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' -d '{
  "source": "BUREAU_A",
  "payload": {"annual_income":60000,"debt_total":10000,"credit_limit":20000,"credit_used":4000,
              "payments_on_time":50,"payments_late":2,"account_age_years":5,"inquiries":1}}'
```

## How the score is calculated
A weighted model in `ScoreCalculator`, giving a score from 300 to 850:

| Factor | Weight |
|---|---|
| Payment history (on-time ratio) | 35% |
| Credit utilisation | 30% |
| Account age (full marks at 10 years) | 15% |
| Debt-to-income | 10% |
| Hard inquiries | 10% |

Rating bands: Poor < 580 ≤ Fair < 670 ≤ Good < 740 ≤ Very good < 800 ≤ Exceptional.

## Security and data protection
- Stateless **JWT** (HS256). The gateway validates it and passes it on. Each service validates it again.
- **RBAC**: customers can only read their own data. Officers can read anyone's. Registration can never create an officer.
- Emails are **masked** in API responses (`PartialMaskingSerializer`). Raw submitted payloads are stored **AES-256-GCM encrypted**.
- **Log4j 2.17.2** (the version Boot 2.5.4 ships with is vulnerable to Log4Shell, so it is overridden in the parent POM).
- Secrets come from environment variables: `JWT_SECRET` (min 32 chars), `CRYPTO_SECRET`, `DB_USER`, `DB_PASSWORD`. **The built-in defaults are for local development only.**

## Logging
Log4j2 writes to the console and `logs/app.log`. To also ship logs to **Splunk** (HTTP Event Collector):

```bash
export LOGGING_CONFIG=classpath:log4j2-splunk.xml
export SPLUNK_HEC_URL=https://your-splunk:8088/services/collector/event
export SPLUNK_HEC_TOKEN=<token>
```

## Tests and CI
- `mvn test` runs JUnit 5 and Mockito unit tests: score calculation, alert thresholds, the user service, data mappers, report rendering, JWT, masking, AES and the gateway filter.
- JaCoCo writes a coverage report to `target/site/jacoco` for SonarQube.
- `Jenkinsfile` builds, tests and creates Docker images. The `Dockerfile` builds any service: `docker build --build-arg SERVICE=report-service .`

## Project structure
```
.
├── api-gateway/              Spring Cloud Gateway
├── user-service/             auth + users
├── data-collection-service/  ingestion + Kafka producer
├── credit-scoring-service/   Kafka consumer, scoring, cache, alerts
├── report-service/           async PDF/HTML reports
├── common/                   shared security, exceptions, events, utilities
├── frontend/                 React dashboard
├── docs/                     interview alignment notes
├── docker-compose.yml        MySQL, Redis, Kafka, MailHog
├── Dockerfile · Jenkinsfile
└── pom.xml                   parent POM (Java 11, Boot 2.5.4)
```

## Known limitations
- All services share one MySQL schema (simple to run, not ideal for strict service isolation).
- The scoring model is rule-based, not machine learning.
- External credit bureaus are simulated by the format mappers, so there are no real third-party calls.
- Reports are not paginated.
