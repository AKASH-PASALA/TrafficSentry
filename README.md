# TrafficSentry 
### Distributed API Rate Limiter & Traffic Management System

TrafficSentry is a distributed API traffic management system built with Spring Boot, Redis and Nginx. It monitors incoming HTTP requests, enforces configurable rate limits and protects backend services from excessive traffic.

It uses Redis as a centralized counter store, allowing multiple Spring Boot instances to share rate-limit information consistently.

##  Key Features

- **HTTP Request Monitoring:** Captures client IP addresses, HTTP methods and request URIs.
- **Distributed Rate Limiting:** Maintains shared request counters using Redis.
- **Atomic Operations:** Uses Redis Lua scripts to perform counter operations atomically.
- **Fixed-Window Algorithm:** Limits requests within a configurable time window.
- **Load Balancing:** Distributes incoming requests across multiple Spring Boot instances using Nginx.
- **HTTP 429 Handling:** Rejects requests that exceed configured limits.
- **Fail-Closed Behavior:** Returns HTTP 503 when Redis is unavailable rather than bypassing rate limiting.
- **API Documentation:** Provides interactive Swagger UI documentation.
- **Automated Testing:** Includes unit tests and Redis integration tests.

## System Architecture

```mermaid
flowchart TD
    A[Client Requests] --> B[Nginx Load Balancer]

    B --> C[Spring Boot Instance 1]
    B --> D[Spring Boot Instance 2]

    C --> E[Request Logging Filter]
    D --> F[Request Logging Filter]

    E --> G[Redis Rate Limiter]
    F --> G

    G --> H[(Redis)]

    E --> I[REST API]
    F --> J[REST API]

    I --> K[HTTP Response]
    J --> K
```

### Request Processing Flow

1. A client sends an HTTP request.
2. Nginx distributes the request to an available Spring Boot instance.
3. The request logging filter extracts client information.
4. The Redis rate limiter checks the client's request count.
5. Redis executes an atomic Lua script to update and retrieve the counter.
6. If the request is within the configured limit, it proceeds to the API.
7. If the limit is exceeded, TrafficSentry returns HTTP 429.
8. If Redis is unavailable, TrafficSentry returns HTTP 503.

##  Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot 4.2.0 | Backend application framework |
| Spring Web MVC | REST API development |
| Spring Data Redis | Redis integration |
| Redis 7 | Distributed request counter storage |
| Lua | Atomic Redis operations |
| Nginx | Load balancing |
| Docker | Application containerization |
| Docker Compose | Multi-container orchestration |
| Maven | Dependency management and build |
| JUnit | Automated testing |
| SpringDoc OpenAPI | API documentation |

##  Rate Limiting Configuration

TrafficSentry currently uses a fixed-window rate-limiting algorithm.

Default configuration:

| Configuration | Default Value |
|---|---:|
| Maximum requests | 5 |
| Time window | 60 seconds |
| HTTP status when exceeded | 429 |
| HTTP status when Redis is unavailable | 503 |

The rate limit is currently applied per client IP address across API routes.

Configuration can be changed through environment variables:

```properties
RATE_LIMIT_MAX_REQUESTS=5
RATE_LIMIT_WINDOW_SECONDS=60
REDIS_HOST=localhost
REDIS_PORT=6379
```

##  Running with Docker Compose

### Prerequisites

- Java 21
- Docker Desktop
- Git

### 1. Clone the repository

```bash
git clone https://github.com/AKASH-PASALA/TrafficSentry.git
cd TrafficSentry
```

Replace the repository URL if your GitHub repository uses a different name.

### 2. Start the application

```bash
docker compose up --build -d
```

This starts:

- Redis
- Spring Boot Instance 1
- Spring Boot Instance 2
- Nginx Load Balancer

### 3. Check container status

```bash
docker compose ps
```

### 4. Access the application

Base URL:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

##  API Endpoints

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/status` | Checks application status |
| GET | `/api/health` | Checks application health |
| POST | `/api/redis/{key}/{value}` | Stores a Redis test value |
| GET | `/api/redis/{key}` | Retrieves a Redis test value |

Rate limiting is enforced by the request filter for applicable API requests.

##  Testing

Run automated tests:

```powershell
.\mvnw.cmd clean test
```

The test suite covers:

- Fixed-window rate limiter behavior.
- Redis-backed rate limiting.
- Request rejection after the configured limit.
- Independent client counters.
- Redis key expiration.
- Spring Boot application context.

### Verified Test Results

The automated test suite completed successfully.

Additional manual verification:

| Test | Result |
|---|---|
| Multiple application instances | Passed |
| Nginx load balancing | Passed |
| Shared Redis counters | Passed |
| Concurrent request test | Passed |
| Redis failure handling | Passed |
| Swagger UI | Passed |

### Performance Measurement

A sequential test of 1,000 HTTP requests was performed using PowerShell and curl.

| Metric | Measured Result |
|---|---:|
| Total requests | 1,000 |
| Average response time | 11.13 ms |
| Minimum response time | 3.81 ms |
| Maximum response time | 42.05 ms |
| HTTP 200 responses | 5 |
| HTTP 429 responses | 995 |

**Note:** This was a sequential test with the configured limit of five requests per client IP per 60 seconds. The response-time measurements include rejected requests. These results are not a maximum-throughput benchmark or a concurrent-user performance benchmark.

##  Reliability and Security Considerations

- Redis-backed counters are shared across application instances.
- Atomic Lua execution prevents concurrent requests from independently exceeding the counter limit.
- The application fails closed when Redis becomes unavailable.
- Nginx forwards client IP information to backend instances.

Before production deployment, additional security measures should include:

- Restricting access to Redis.
- Enabling Redis authentication and TLS where appropriate.
- Trusting forwarded IP headers only from trusted proxies.
- Protecting configuration secrets.
- Adding application health checks and monitoring.
- Reviewing rate-limit identity and client authentication strategies.

##  Project Structure

```text
trafficsentry/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/devhub/myapp/trafficsentry/
│   │   │       ├── controller/
│   │   │       ├── filter/
│   │   │       ├── service/
│   │   │       └── TrafficsentryApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── nginx/
│   └── nginx.conf
│
├── Dockerfile
├── docker-compose.yml
├── .dockerignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

*The directory structure above represents the main application organization; additional files may exist in the repository.*

##  Learning Outcomes

This project demonstrates practical experience with:

- Backend engineering using Spring Boot.
- REST API request filtering.
- Distributed system fundamentals.
- Redis data structures and atomic operations.
- Concurrency and thread-safe request processing.
- Reverse proxies and load balancing.
- Docker-based application deployment.
- Automated integration testing.
- API documentation using OpenAPI.

##  Author

**Akash Pasala**

Computer Science and Engineering Student

GitHub: https://github.com/AKASH-PASALA

---

*TrafficSentry — Keeping backend traffic under control.*