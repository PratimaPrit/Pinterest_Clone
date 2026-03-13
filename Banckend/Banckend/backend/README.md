# Pinterest Backend Microservices

A Pinterest-like backend application built with Spring Boot Microservices architecture.

## 🏗️ Architecture

```
┌─────────────┐      ┌──────────────┐
│   Client    │─────▶│  API Gateway │
└─────────────┘      │    :8080     │
                     └──────┬───────┘
                            │
       ┌────────────┬───────┼───────┬────────────┐
       ▼            ▼       ▼       ▼            ▼
┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
│  User    │ │ Content  │ │  Search  │ │ Business │
│ Service  │ │ Service  │ │ Service  │ │ Service  │
│  :8081   │ │  :8082   │ │  :8083   │ │  :8084   │
└────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘
     │            │            │            │
     ▼            ▼            ▼            ▼
┌──────────────────────────────────────────────────┐
│                    MySQL                         │
│  pinterest_users  pinterest_content  pinterest_business │
└──────────────────────────────────────────────────┘
```

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+
- HashiCorp Consul (for service discovery)

### 1. Start Infrastructure

```bash
# Start MySQL
mysql -u root -p

# Create databases (or let Hibernate auto-create)
source database/01_user_service.sql
source database/02_content_service.sql
source database/03_business_service.sql
source database/04_sample_data.sql

# Start Consul (Docker)
docker run -d --name consul -p 8500:8500 consul:latest
```

### 2. Build All Services

```bash
cd pinterest-parent
mvn clean install -DskipTests
```

### 3. Start Services

Start each service in a separate terminal:

```bash
# Terminal 1: User Service
cd user-service && mvn spring-boot:run

# Terminal 2: Content Service
cd content-service && mvn spring-boot:run

# Terminal 3: Search Service
cd search-service && mvn spring-boot:run

# Terminal 4: Business Service
cd business-service && mvn spring-boot:run

# Terminal 5: API Gateway
cd gateway-service && mvn spring-boot:run
```

## 📚 Services Overview

| Service | Port | Description |
|---------|------|-------------|
| API Gateway | 8080 | Entry point, routing, JWT validation |
| User Service | 8081 | Authentication, follows, invitations |
| Content Service | 8082 | Pins and boards management |
| Search Service | 8083 | Search and discovery |
| Business Service | 8084 | Business profiles and campaigns |

## 🔐 Security

- **JWT Authentication**: All protected endpoints require `Authorization: Bearer <token>`
- **BCrypt Password Hashing**
- **Circuit Breaker**: Login protected with rate limiting (3 attempts/30s)

## 📖 API Documentation

Swagger UI available at: `http://localhost:{port}/swagger-ui.html`

- Gateway: http://localhost:8080/swagger-ui.html
- User Service: http://localhost:8081/swagger-ui.html
- Content Service: http://localhost:8082/swagger-ui.html
- Search Service: http://localhost:8083/swagger-ui.html
- Business Service: http://localhost:8084/swagger-ui.html

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run with coverage
mvn test jacoco:report
```

## 📁 Project Structure

```
pinterest-parent/
├── pom.xml                 # Parent POM
├── common-lib/             # Shared DTOs and utilities
├── user-service/           # Authentication & Social
├── content-service/        # Pins & Boards
├── search-service/         # Search & Discovery
├── business-service/       # Business & Ads
├── gateway-service/        # API Gateway
├── database/               # DDL scripts
└── postman/                # API collection
```

## 🔧 Configuration

Each service has its own `application.yml`. Key configurations:

- **Database**: `localhost:3306` with `root/root`
- **Consul**: `localhost:8500`
- **JWT Secret**: Configured in application.yml

## 📬 Postman Collection

Import `postman/pinterest-api.postman_collection.json` into Postman.

### Sample Test Flow

1. **Register**: POST `/api/users/register`
2. **Login**: POST `/api/users/login` (saves token automatically)
3. **Create Board**: POST `/api/boards`
4. **Create Pin**: POST `/api/pins`
5. **Search**: GET `/api/search/pins?q=keyword`

## ⚡ Resilience Features

- **Circuit Breaker**: Protects all services with fallbacks
- **Rate Limiting**: Login attempts: 3 per 30 seconds
- **Timeout**: 3 second timeout for all service calls
- **Caching**: Search results cached for 5 minutes

## 📊 Monitoring

Actuator endpoints available:
- Health: `/actuator/health`
- Metrics: `/actuator/metrics`
- Circuit Breakers: `/actuator/circuitbreakers`

## 🎯 Tech Stack

- Java 17
- Spring Boot 3.2
- Spring Cloud Gateway
- Spring Cloud Consul
- Spring Data JPA
- MySQL
- Resilience4j
- JWT (jjwt)
- Lombok
- ModelMapper
- Swagger/OpenAPI
- JUnit 5 + Mockito
