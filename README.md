# Secure API

**Secure API** is a multi-tenant API gateway and rate-limiting service built with Java, Spring Boot, Redis, MySQL, and Caffeine.

It authenticates tenant requests with API keys, manages tenant-specific policies, and applies an atomic token bucket algorithm before traffic reaches a protected backend. The gateway is backend-agnostic, so consumers do not need to install a language-specific SDK.

[![Java](https://img.shields.io/badge/Java-25-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-brightgreen)](https://spring.io/projects/spring-boot)
[![Redis](https://img.shields.io/badge/Redis-Required-red)](https://redis.io/)
[![MySQL](https://img.shields.io/badge/MySQL-Required-blue)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-TBD-lightgrey)](#license)

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Requirements](#requirements)
- [Configuration](#configuration)
- [Quick Start](#quick-start)
- [API Reference](#api-reference)
- [Token Bucket Behavior](#token-bucket-behavior)
- [Security Model](#security-model)
- [Caching](#caching)
- [Performance](#performance)
- [Error Responses](#error-responses)
- [Development](#development)
- [Project Status](#project-status)
- [License](#license)

---

## Overview

Secure API provides the following flow:

1. A tenant registers and receives a 256-bit, URL-safe API key.
2. The tenant creates a rate-limit policy with a bucket capacity and refill rate.
3. A protected request supplies the tenant API key and policy information.
4. Secure API validates the tenant and policy, identifies the bucket by tenant, policy, and client IP, and executes the check atomically in Redis.
5. The caller receives an allow or deny decision and the time until the next token becomes available.

The current rate-limit check does not proxy or forward a request to a backend. It is an API decision service that applications can call before serving or forwarding their own traffic.

---

## Features

- Atomic Redis-backed token bucket using Lua
- Redis `TIME` for consistent refill calculations across application instances
- Multi-tenant API-key and policy lookup
- Tenant and policy isolation in bucket keys
- BCrypt password hashing
- SHA-256 API-key fingerprints
- JWT authentication for protected endpoints
- Caffeine cache configuration for API-key and policy lookups
- Short Redis and database connection timeouts
- Consistent JSON validation and application error responses
- Per-request remaining-token and retry information
- MySQL-backed tenant, user, membership, policy, subsidiary, and credential records

---

## Architecture

```mermaid
flowchart LR
    Client[Client application] -->|JWT + X-API-Key| Gateway[Secure API / Spring Boot]
    Gateway -->|API key lookup| Cache[Caffeine cache]
    Gateway -->|Cache miss| MySQL[(MySQL)]
    Gateway -->|Atomic Lua check| Redis[(Redis token buckets)]
    Redis --> Decision{Allowed?}
    Decision -->|Yes| Allow[Allowed response]
    Decision -->|No| Deny[429-style decision]
```

The token bucket key has the form:

```text
rateLimit:<tenantId>:<policyId>:<userIp>
```

The bucket lives in Redis for one hour after its last update.

---

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Application framework | Spring Boot 4.0.6 |
| Web | Spring Web MVC |
| Security | Spring Security, JJWT |
| Password hashing | BCrypt |
| API-key hashing | SHA-256 |
| Policy and tenant storage | Spring Data JPA, MySQL |
| Rate-limit state | Spring Data Redis, Redis Lua script |
| Hot lookup cache | Caffeine |
| Validation | Jakarta Bean Validation |
| Build tool | Maven Wrapper |

---

## Requirements

- Java 25 or compatible JDK
- Maven Wrapper included in the repository
- MySQL 8 or a compatible MySQL instance
- Redis 7 or a compatible Redis instance
- A Base64-encoded JWT signing secret

No external Maven installation is required; use `./mvnw`.

---

## Configuration

Secure API uses environment variables through `application.properties`.

Create a `.env` file in the repository root:

```dotenv
SERVER_PORT=8080

DB_URL=jdbc:mysql://localhost:3306/rate_limiter_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=secure_api
DB_PASSWORD=replace-with-a-strong-password

REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_TIMEOUT=300ms
REDIS_CONNECT_TIMEOUT=1s

JWT_SECRET=<base64-encoded-secret>
```

Generate a suitable signing secret with:

```bash
openssl rand -base64 32
```

The `.env` file is ignored by Git. Never commit database credentials or the JWT signing secret.

Create the database before starting the application:

```sql
CREATE DATABASE rate_limiter_db;
```

Hibernate uses `spring.jpa.hibernate.ddl-auto=update`, so entities can create or update the schema on startup.

---

## Quick Start

### 1. Start MySQL and Redis

For local services on their default ports:

```bash
# Verify Redis
redis-cli ping

# Verify MySQL
mysql -u secure_api -p -e "SELECT 1"
```

### 2. Configure the environment

Create and populate `.env` using the variables from [Configuration](#configuration).

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The default local URL is:

```text
http://localhost:8080
```

### 4. Run tests

```bash
./mvnw test
```

---

## API Reference

### Authentication headers

| Header | Used for | Format |
|---|---|---|
| `Authorization` | Login-issued JWT on protected endpoints | `Bearer <jwt>` |
| `X-API-Key` | Tenant and API-key operations | Plain generated API key |

The API-key header is separate from the bearer token. Store API keys server-side and never expose them in client-side source or browser requests.

### Register a tenant

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "companyName": "Acme Inc",
  "firstName": "Asha",
  "lastName": "Patel",
  "email": "asha@acme.com",
  "password": "replace-with-strong-password"
}
```

Response:

```http
201 Created
```

```json
{
  "apiKey": "rl_live_...",
  "status": "ACTIVE",
  "createdAt": "2026-12-30T22:47:32"
}
```

The API key is returned once. Secure API stores only its SHA-256 fingerprint and a short key hint.

### Log in

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "asha@acme.com",
  "password": "replace-with-strong-password"
}
```

Response:

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

The JWT is signed by the issuer `secureapi` and expires after 900 seconds by default.

### Create a policy

```http
POST /api/policies
Authorization: Bearer <jwt>
X-API-Key: <tenant-api-key>
Content-Type: application/json
```

```json
{
  "policyName": "Public API",
  "capacity": 100,
  "refillRate": 10,
  "identityType": "IP"
}
```

Supported identity values:

- `TENANT`
- `USER`
- `IP`
- `API_KEY`

The current bucket implementation derives identity from the `tenantId`, `policyId`, and `userIp` supplied to the rate-limit check. `identityType` is retained as policy metadata and is not yet used to change bucket construction.

Success response:

```http
201 Created
```

```json
{
  "policyId": "<uuid>",
  "policyName": null,
  "capacity": 100,
  "refillRate": 10.0,
  "identityType": null,
  "createdAt": null
}
```

> **Implementation note:** policy creation currently stores the capacity and refill rate but does not yet map `policyName`, `identityType`, or response timestamps in `PolicyService`.

### Create a subsidiary tenant

```http
POST /api/subsidiary
Authorization: Bearer <jwt>
X-API-Key: <parent-api-key>
Content-Type: application/json
```

```json
{
  "companyName": "Acme Europe"
}
```

Success response:

```http
201 Created
```

```json
{
  "companyName": "Acme Europe",
  "parentCompanyName": "Acme Inc",
  "apiKey": "rl_live_...",
  "status": "ACTIVE",
  "createdAt": "2026-12-30T22:47:32"
}
```

### Check a rate limit

```http
POST /api/rate-limit
Authorization: Bearer <jwt>
X-API-Key: <tenant-api-key>
Content-Type: application/json
```

```json
{
  "policyId": "<uuid>",
  "userIp": "203.0.113.10"
}
```

Allowed response:

```json
{
  "retryAfter": 0.0,
  "allowed": true,
  "message": "Allowed",
  "limit": 100,
  "remainingTokens": 99,
  "policyId": "<uuid>"
}
```

Denied response:

```json
{
  "retryAfter": 1.0,
  "allowed": false,
  "message": "Rate Limit Exceeded",
  "limit": 100,
  "remainingTokens": 0,
  "policyId": "<uuid>"
}
```

`retryAfter` is a rounded number of seconds until the missing token can be refilled.

### Cache statistics

```http
GET /debug/cache-stats
Authorization: Bearer <jwt>
```

This endpoint returns Caffeine cache hit, miss, load, and eviction statistics.

---

## Token Bucket Behavior

The Lua script performs the complete read-refill-consume operation atomically in Redis.

- A new bucket starts with `capacity` tokens.
- One token is consumed per allowed request.
- `refillRate` adds tokens per second.
- The bucket never grows beyond `capacity`.
- Redis `TIME` supplies the refill timestamp.
- Bucket state expires after 3600 seconds.
- An empty bucket returns a whole-second `retryAfter`.
- Full buckets discard elapsed leftover time, preventing idle time from being accumulated and spent later.

Example:

```text
capacity = 10
refillRate = 2 tokens/second
```

The bucket holds at most 10 tokens and replenishes at two tokens per second.

---

## Security Model

### Passwords

Passwords are encoded with BCrypt before persistence and are never returned in API responses.

### API keys

API keys are generated with `SecureRandom`, contain 32 random bytes, and use a `rl_live_` prefix. Secure API stores:

- A SHA-256 fingerprint for lookup
- A short key hint for support
- The associated tenant
- An active/inactive status

The plaintext key is returned at registration or subsidiary creation and cannot be recovered later.

### Tenant isolation

Policy lookup is scoped to both tenant ID and policy ID. Redis bucket keys include tenant ID, policy ID, and client IP, preventing one tenant or user bucket from affecting another.

### JWT authentication

Login returns a bearer JWT containing the user ID as the subject. Protected endpoints require the JWT to belong to an active user and use the JWT issuer and signing secret to validate the token.

### Request validation

Request DTOs use Jakarta validation constraints, and validation failures are returned as structured `400 Bad Request` responses.

---

## Caching

Secure API defines Caffeine caches for:

| Cache | Maximum entries | Default expiration |
|---|---|---|
| `apiCache` | 10,000 | 60 seconds |
| `policyCache` | 2,000 | 300 seconds |

Cached lookups reduce MySQL reads for API-key and policy metadata. Redis remains the source of truth for token balance and retry state.

The current `application.properties` sets `spring.cache.type=none`. Change or remove that setting if Caffeine caching should be enabled for runtime lookup caching.

---

## Performance

The project previously published Apache JMeter measurements using a laptop where the application, MySQL, Redis, and JMeter ran on the same machine.

Test setup:

- 50 concurrent users
- 5-second ramp-up
- 30-second duration

| Workload | Cache lookup | Throughput | p95 | p99 |
|---|---|---:|---:|---:|
| Random keys | Enabled | 21,508.8 req/s | 3.67 ms | 3.67 ms |
| Random keys | Disabled | 19,349.5 req/s | 4.00 ms | 8.00 ms |
| Single key | Enabled | 16,757.6 req/s | 4.00 ms | 4.33 ms |
| Single key | Disabled | 14,904.1 req/s | 4.00 ms | 5.00 ms |

These are local comparative measurements, not production benchmarks. Cache-enabled runs improved throughput by approximately 11-12% and reduced tail latency significantly for random-key workloads.

---

## Error Responses

Application errors use a consistent JSON structure:

```json
{
  "error": "Unauthorized",
  "message": "Invalid or missing API key"
}
```

| Status | Meaning |
|---|---|
| `400 Bad Request` | Invalid JSON or failed request validation |
| `401 Unauthorized` | Missing or invalid JWT or API key |
| `403 Forbidden` | Tenant or user is inactive |
| `404 Not Found` | Requested user or policy was not found |
| `409 Conflict` | Tenant or user already exists |
| `429-style decision` | The Lua result reports `allowed: false` |
| `503 Service Unavailable` | Database or storage access is temporarily unavailable |

---

## Development

Useful Maven commands:

```bash
# Compile
./mvnw compile

# Run tests
./mvnw test

# Package executable JAR
./mvnw clean package

# Run the packaged application
java -jar target/rateLimiterApp-0.0.1-SNAPSHOT.jar
```

Repository layout:

```text
src/main/java/
  com/ayush/rateLimiterApp/
    authManagement/
    tenantManagement/
    apiCredentialManagement/
    PolicyManagement/
    subsidiaryManagement/
    invitationManagement/
    rateLimiting/
    routing/
    cache/
    security/
    globalException/
src/main/resources/
  application.properties
  scripts/tokenBucket.lua
src/test/
```

---

## Project Status

Implemented:

- Tenant and user registration
- BCrypt password storage
- SHA-256 API-key fingerprinting
- JWT login
- Policy creation
- Subsidiary tenant creation
- Redis Lua token bucket
- Caffeine lookup caches
- Consistent exception handling
- JMeter load-test baseline

Known incomplete areas:

- Backend request routing and proxy forwarding
- User invitation endpoint implementation
- Policy name and identity metadata persistence in the policy creation service
- Automated Lua and end-to-end integration coverage
- Docker and Docker Compose support
- Metrics and health checks
- CI/CD pipeline

---

## License

No license has been added to this repository. Add a license file before publishing the project for public use or distribution.
