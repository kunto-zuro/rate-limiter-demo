# 🚦 Rate Limiter Demo

> **IMPORTANT - PROJECT CONTEXT FOR AI ASSISTANTS:**
> Project ini adalah **demo interaktif rate limiting** dengan 4 algoritma (Token Bucket, Fixed Window, Sliding Window, Leaky Bucket) yang dibuat untuk keperluan presentasi ke team (audience: Backend & Frontend developers). Tech stack: Spring Boot 3.5.6 + Java 17 + Redis (localhost:6379) + Vanilla HTML/JS frontend. Semua fitur sudah lengkap dan working. Redis wajib running untuk testing.

---

Demo project untuk memahami konsep dan implementasi **Rate Limiting** menggunakan Spring Boot dan Redis. Project ini mengimplementasikan 4 algoritma rate limiting yang berbeda dengan frontend interaktif untuk testing.

## 📋 Daftar Isi

- [Project Context](#-project-context-ai-assistant-quick-reference)
- [Fitur](#-fitur)
- [Algoritma Rate Limiting](#-algoritma-rate-limiting)
- [Tech Stack](#-tech-stack)
- [Prerequisites](#-prerequisites)
- [Cara Menjalankan](#-cara-menjalankan)
- [Testing API](#-testing-api)
- [Struktur Project](#-struktur-project)
- [Konfigurasi](#-konfigurasi)
- [Development History](#-development-history)

## 🤖 Project Context (AI Assistant Quick Reference)

**Saat new chat dengan AI assistant, ini adalah konteks lengkap yang dibutuhkan:**

### What is this project?
Interactive rate limiting demo dengan 4 algoritma berbeda untuk presentasi ke team (mixed audience: BE + FE developers).

### Tech Stack
- **Backend:** Spring Boot 3.5.6, Java 17, Maven
- **Storage:** Redis (localhost:6379) - **WAJIB RUNNING**
- **Frontend:** Vanilla HTML/CSS/JavaScript (no framework)
- **Package:** `com.demo.ratelimiter.*`

### Architecture Overview
```
User Browser (index.html + app.js)
    ↓ HTTP Requests
Spring Boot REST API (@RateLimit annotation)
    ↓ AOP Interceptor (RateLimitAspect)
    ↓ Algorithm Selection (TokenBucket/FixedWindow/SlidingWindow/LeakyBucket)
    ↓ Redis Operations
Redis Server (localhost:6379)
```

### Key Components

**Backend (Java):**
- `@RateLimit` annotation - Declarative rate limiting
- `RateLimitAspect` - AOP interceptor yang handle semua requests
- 4 Algorithm implementations (implements `RateLimiter` interface):
  - `TokenBucketRateLimiter` - Burst traffic support
  - `FixedWindowRateLimiter` - Simple counter per window
  - `SlidingWindowRateLimiter` - Accurate, uses Redis sorted sets
  - `LeakyBucketRateLimiter` - Smooth throughput
- `RateLimitDemoController` - 4 endpoints untuk testing + 1 quota endpoint
- `GlobalExceptionHandler` - Return HTTP 429 saat limit exceeded

**Frontend (JavaScript):**
- `index.html` - 4 tabs UI (Bootstrap-like styling, no framework)
- `app.js` - API calls, real-time quota updates, logging

**Configuration:**
- `application.properties` - All limits are configurable
- Redis keys: `{algorithm}:{clientIP}` format
- Client identification: IP address (dari X-Forwarded-For atau RemoteAddr)

### API Endpoints
```
GET /api/token-bucket     → Rate limited: 10 req/60s
GET /api/fixed-window     → Rate limited: 5 req/30s
GET /api/sliding-window   → Rate limited: 8 req/60s
GET /api/leaky-bucket     → Rate limited: 6 req/45s
GET /api/quota/{algorithm} → Get remaining quota
```

### Common Tasks

**Run the app:**
```bash
# Prerequisites: Redis must be running on port 6379
redis-server  # Start Redis first
mvn spring-boot:run
# Access: http://localhost:8080
```

**Modify rate limits:**
Edit `src/main/resources/application.properties`:
```properties
ratelimiter.token-bucket.limit=10
ratelimiter.token-bucket.window-seconds=60
```

**Add new endpoint with rate limiting:**
```java
@GetMapping("/new-endpoint")
@RateLimit(algorithm = AlgorithmType.TOKEN_BUCKET, limit = 5, windowSeconds = 30)
public ApiResponse newEndpoint() { ... }
```

**Debug Redis:**
```bash
redis-cli
> KEYS *
> GET token_bucket:127.0.0.1
> ZRANGE sliding_window:127.0.0.1 0 -1 WITHSCORES
```

### Known Issues & Solutions
- **Issue:** Compile error `cannot find symbol: variable limit` di `LeakyBucketRateLimiter`
  - **Fixed:** Method `getResetTimeSeconds` sudah disimplify untuk return TTL dari Redis
- **Issue:** Redis connection refused
  - **Solution:** Start redis-server before running app
- **Issue:** Port 8080 in use
  - **Solution:** Change port di application.properties, update API_BASE_URL di app.js

### Project Status
✅ **COMPLETE & WORKING** - All features implemented and tested. Ready untuk demo.

---

## ✨ Fitur

- ✅ 4 Algoritma Rate Limiting (Token Bucket, Fixed Window, Sliding Window, Leaky Bucket)
- ✅ Annotation-based rate limiting (@RateLimit)
- ✅ Redis untuk distributed rate limiting
- ✅ Frontend interaktif untuk demo
- ✅ REST API dengan response HTTP 429 (Too Many Requests)
- ✅ Real-time quota tracking
- ✅ Configurable limits via application.properties
- ✅ Logging untuk monitoring

## 🎯 Algoritma Rate Limiting

### 1. Token Bucket
**Limit:** 10 requests / 60 detik

- Token ditambahkan ke bucket dengan rate tetap
- Setiap request mengkonsumsi 1 token
- ✅ **Kelebihan:** Memungkinkan burst traffic
- ❌ **Kekurangan:** Bisa mengizinkan burst besar jika bucket penuh

**Use Case:** API yang perlu handle spike traffic mendadak (e.g., notification service, payment gateway)

### 2. Fixed Window
**Limit:** 5 requests / 30 detik

- Menghitung requests dalam window waktu tetap
- Window di-reset setelah periode tertentu
- ✅ **Kelebihan:** Simple dan efisien
- ❌ **Kekurangan:** Bisa allow double rate di boundary window

**Use Case:** Basic rate limiting untuk internal APIs atau services dengan traffic predictable

### 3. Sliding Window Log
**Limit:** 8 requests / 60 detik

- Menyimpan log timestamp setiap request
- Menggunakan true sliding window
- ✅ **Kelebihan:** Akurat, tidak ada boundary problem
- ❌ **Kekurangan:** Memori usage lebih tinggi

**Use Case:** Public APIs yang butuh akurasi tinggi (e.g., OpenAI API, Stripe API)

### 4. Leaky Bucket
**Limit:** 6 requests / 45 detik

- Requests "bocor" dengan rate konstan
- Smoothing traffic bursts
- ✅ **Kelebihan:** Traffic output smooth dan predictable
- ❌ **Kekurangan:** Tidak fleksibel untuk burst

**Use Case:** Downstream systems yang butuh steady throughput (e.g., database writes, third-party API calls)

## 🛠 Tech Stack

- **Backend:** Spring Boot 3.5.6 (Java 17)
- **Database:** Redis 7.x
- **Frontend:** Vanilla HTML/CSS/JavaScript
- **Build Tool:** Maven

## 📦 Prerequisites

Pastikan sudah terinstall:

- ☕ Java 17 atau lebih tinggi
- 🔴 Redis Server (running di port 6379)
- 📦 Maven 3.6+

### Install Redis (Windows)

1. Download Redis untuk Windows dari: https://github.com/microsoftarchive/redis/releases
2. Extract dan jalankan `redis-server.exe`
3. Verify dengan command: `redis-cli ping` (harus return "PONG")

### Install Redis (Mac/Linux)

```bash
# Mac
brew install redis
redis-server

# Linux
sudo apt-get install redis-server
sudo systemctl start redis
```

## 🚀 Cara Menjalankan

### 1. Clone Repository

```bash
cd rate-limiter-demo
```

### 2. Pastikan Redis Running

```bash
# Test koneksi Redis
redis-cli ping
# Output: PONG
```

### 3. Build Project

```bash
mvn clean install
```

### 4. Run Application

```bash
mvn spring-boot:run
```

Atau run class `RateLimiterDemoApplication.java` dari IDE.

### 5. Akses Frontend

Buka browser:
```
http://localhost:8080
```

## 🧪 Testing API

### Menggunakan cURL

```bash
# Token Bucket
curl http://localhost:8080/api/token-bucket

# Fixed Window
curl http://localhost:8080/api/fixed-window

# Sliding Window
curl http://localhost:8080/api/sliding-window

# Leaky Bucket
curl http://localhost:8080/api/leaky-bucket

# Cek Quota
curl http://localhost:8080/api/quota/token-bucket
```

### Response Sukses (200 OK)

```json
{
  "success": true,
  "message": "Token Bucket: Request successful!",
  "data": {
    "algorithm": "Token Bucket",
    "description": "Allows burst traffic"
  },
  "timestamp": 1234567890
}
```

### Response Rate Limit Exceeded (429 Too Many Requests)

```json
{
  "success": false,
  "message": "Rate limit exceeded. Try again later.",
  "data": {
    "retryAfterSeconds": 45,
    "remainingQuota": 0
  },
  "timestamp": 1234567890
}
```

Headers:
```
Retry-After: 45
X-RateLimit-Remaining: 0
```

## 📁 Struktur Project

```
rate-limiter-demo/
├── src/
│   ├── main/
│   │   ├── java/com/demo/ratelimiter/
│   │   │   ├── RateLimiterDemoApplication.java
│   │   │   ├── algorithm/
│   │   │   │   ├── RateLimiter.java (Interface)
│   │   │   │   ├── TokenBucketRateLimiter.java
│   │   │   │   ├── FixedWindowRateLimiter.java
│   │   │   │   ├── SlidingWindowRateLimiter.java
│   │   │   │   └── LeakyBucketRateLimiter.java
│   │   │   ├── annotation/
│   │   │   │   └── RateLimit.java
│   │   │   ├── aspect/
│   │   │   │   └── RateLimitAspect.java (AOP Interceptor)
│   │   │   ├── config/
│   │   │   │   ├── RedisConfig.java
│   │   │   │   └── WebConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── RateLimitDemoController.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── dto/
│   │   │   │   ├── ApiResponse.java
│   │   │   │   └── QuotaInfo.java
│   │   │   └── exception/
│   │   │       └── RateLimitExceededException.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html
│   │           └── app.js
│   └── test/
├── pom.xml
└── README.md
```

## ⚙️ Konfigurasi

Edit `src/main/resources/application.properties`:

```properties
# Server
server.port=8080

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Rate Limiter Limits (Configurable!)
# Token Bucket
ratelimiter.token-bucket.limit=10
ratelimiter.token-bucket.window-seconds=60

# Fixed Window
ratelimiter.fixed-window.limit=5
ratelimiter.fixed-window.window-seconds=30

# Sliding Window
ratelimiter.sliding-window.limit=8
ratelimiter.sliding-window.window-seconds=60

# Leaky Bucket
ratelimiter.leaky-bucket.limit=6
ratelimiter.leaky-bucket.window-seconds=45
```

## 🎓 Cara Demo ke Rekan-Rekan

### 1. Penjelasan Konsep (5 menit)

Jelaskan mengapa rate limiting penting:
- ✅ Melindungi sistem dari abuse/DDoS
- ✅ Fair usage untuk semua users
- ✅ Menghemat resources
- ✅ SLA compliance

### 2. Live Demo Frontend (10 menit)

1. Buka http://localhost:8080
2. Tunjukkan 4 tabs untuk algoritma berbeda
3. Klik "Send Request" dan lihat real-time quota updates
4. Klik "Send Burst" untuk simulate traffic spike
5. Tunjukkan log dan HTTP 429 response saat limit exceeded
6. Highlight perbedaan behavior tiap algoritma

### 3. Code Walkthrough - Backend (10 menit)

**Untuk Backend Audience:**

1. **Annotation Usage** (`@RateLimit`)
   ```java
   @RateLimit(
       algorithm = AlgorithmType.TOKEN_BUCKET,
       limit = 10,
       windowSeconds = 60
   )
   ```

2. **AOP Interceptor** (`RateLimitAspect.java`)
   - Bagaimana annotation di-intercept
   - Logic untuk select algorithm
   - Throw exception saat limit exceeded

3. **Algorithm Implementation** (pilih 1-2 algoritma)
   - Token Bucket: Token refill logic
   - Sliding Window: Redis sorted set untuk timestamp log

4. **Redis Data Structures**
   - Token Bucket: String untuk token count
   - Sliding Window: Sorted Set dengan score = timestamp
   - Show data di redis-cli

### 4. Code Walkthrough - Frontend (5 menit)

**Untuk Frontend Audience:**

1. **Tab Switching** (index.html)
2. **API Calls** (app.js - sendRequest function)
3. **Real-time Updates** (updateQuota polling)
4. **Visual Feedback** (progress bar, stats cards)

### 5. Q&A dan Diskusi (10 menit)

Pertanyaan umum:
- "Kapan pakai algoritma mana?"
- "Bagaimana handle distributed system?" (Redis!)
- "Bagaimana monitoring?" (Logging, metrics)
- "Production considerations?" (Redis cluster, rate limit per user vs IP)

## 🔍 Monitoring Redis

```bash
# Connect ke Redis CLI
redis-cli

# Lihat semua keys
KEYS *

# Lihat value (Token Bucket)
GET token_bucket:127.0.0.1

# Lihat sorted set (Sliding Window)
ZRANGE sliding_window:127.0.0.1 0 -1 WITHSCORES

# Monitor real-time commands
MONITOR
```

## 🐛 Troubleshooting

### Redis Connection Error

```
Error: Could not connect to Redis at localhost:6379
```

**Solution:**
```bash
# Start Redis server
redis-server

# Atau di background (Mac/Linux)
redis-server --daemonize yes
```

### Port 8080 Already in Use

**Solution:** Ubah port di `application.properties`:
```properties
server.port=8081
```

Jangan lupa update `API_BASE_URL` di `app.js`.

## 📚 Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Redis Documentation](https://redis.io/documentation)
- [Rate Limiting Patterns](https://cloud.google.com/architecture/rate-limiting-strategies-techniques)

## 📝 Development History

### Session 1 - Initial Development (2025-10-01)

**Context:** User meminta demo project rate limiting untuk presentasi ke team (mixed audience: BE + FE developers).

**Requirements Gathered:**
- 4 algoritma rate limiting (Token Bucket, Fixed Window, Sliding Window, Leaky Bucket)
- Spring Boot + Redis (localhost:6379)
- 2 testing APIs dengan limit berbeda + 1 quota endpoint
- HTTP 429 response saat limit exceeded
- Frontend HTML/JS sederhana (no framework) dengan design yang oke
- Java 17
- Configurable limits via properties

**Implementation:**
1. ✅ Setup Spring Boot project (pom.xml dengan dependencies: web, redis, aop, lombok)
2. ✅ Implemented 4 rate limiter algorithms (semua implements `RateLimiter` interface):
   - `TokenBucketRateLimiter` - Token refill logic dengan Redis strings
   - `FixedWindowRateLimiter` - Window counter dengan auto-expiration
   - `SlidingWindowRateLimiter` - Timestamp log dengan Redis sorted sets
   - `LeakyBucketRateLimiter` - Leak rate calculation
3. ✅ Created `@RateLimit` annotation dengan AOP interceptor (`RateLimitAspect`)
4. ✅ Built REST API dengan 5 endpoints
5. ✅ Exception handling (HTTP 429 + Retry-After header)
6. ✅ Frontend dengan 4 tabs, real-time stats, progress bar, logging
7. ✅ Configuration via application.properties
8. ✅ Comprehensive README with demo guide

**Issues Fixed:**
- Compile error di `LeakyBucketRateLimiter.getResetTimeSeconds()` - variable `limit` tidak available di scope
  - **Solution:** Simplified method untuk return Redis TTL instead of calculating from leak rate

**Final Status:** Project complete dan siap demo. Build successful, semua features working.

**Files Created:**
- Backend: 16 Java files (Application, 4 algorithms, annotation, aspect, config, controller, dto, exception)
- Frontend: 2 files (index.html, app.js)
- Config: application.properties, pom.xml
- Docs: README.md

---

## 👨‍💻 Author

Demo project untuk keperluan presentasi rate limiting.

---

**Happy Demoing! 🎉**

Jika ada pertanyaan atau feedback, silakan diskusikan dengan team!

---

### 🔖 Quick Start Reminder

```bash
# 1. Start Redis
redis-server

# 2. Run app
mvn spring-boot:run

# 3. Open browser
http://localhost:8080

# 4. Test API
curl http://localhost:8080/api/token-bucket
```

**Untuk AI Assistants:** Baca section [Project Context](#-project-context-ai-assistant-quick-reference) di atas untuk context lengkap!
