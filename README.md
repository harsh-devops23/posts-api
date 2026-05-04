# Posts API — Question 3 Solution
### Fix: DB Timeout on Large Dataset  |  Spring Boot 3 + H2 + Caffeine Cache

---

## What's Inside — Project File Structure

```
posts-api/
│
├── pom.xml                                           ← 6 dependencies
├── README.md                                         ← This file
│
├── src/main/resources/
│   ├── application.properties                        ← H2 + Cache + Scheduler config
│   └── data.sql                                      ← 8 sample posts auto-loaded
│
└── src/main/java/com/example/postsapi/
    │
    ├── PostsApiApplication.java                      ← Main class (@EnableCaching + @EnableScheduling)
    │
    ├── config/
    │   └── CacheConfig.java                          ← Caffeine: 60s TTL, max 500 entries, recordStats
    │
    ├── entity/
    │   └── Post.java                                 ← id, post_by, post_dt, post_details + @Index
    │
    ├── repository/
    │   └── PostRepository.java                       ← findAll(Pageable) — auto LIMIT/OFFSET SQL
    │
    ├── model/
    │   ├── PagedPostsResponse.java                   ← Structured page payload
    │   └── ApiResponse.java                          ← Generic response wrapper (same as Q2)
    │
    ├── service/
    │   └── PostService.java                          ← @Cacheable + @CacheEvict core logic
    │
    ├── scheduler/
    │   └── CacheStatsScheduler.java                  ← @Scheduled logs hit/miss every 30 s
    │
    └── controller/
        └── PostController.java                       ← 3 REST endpoints
```

---

## The Problem (Root Cause)

```
GET /getPostsUploaded  →  SELECT * FROM posts  →  TIMEOUT ❌
```

The original API loads **every row** from a social-network Posts table —
potentially millions of records — into heap memory in one query.
This causes:
- Long-running DB transactions → statement timeout
- Massive heap allocation → GC pressure → further slowdown
- Full network payload on every request → client-side lag

---

## The Fix (Two Strategies)

| Strategy | How | Result |
|---|---|---|
| **Pagination** | `PageRequest.of(page, size, Sort.by("postDt").descending())` | Query becomes `LIMIT 20 OFFSET 0` — milliseconds, not minutes |
| **Caching** | `@Cacheable("postsCache")` + Caffeine (60s TTL) | Repeat requests never reach the DB at all |
| **Index** | `@Index(columnList = "post_dt")` on entity | `ORDER BY post_dt` uses index scan, not full table scan |

---

## How to Run

```bash
# 1. Clone / unzip the project
# 2. Open in IntelliJ IDEA
# 3. Run PostsApiApplication.java

# App starts at:
http://localhost:8080

# H2 Console (inspect tables in browser):
http://localhost:8080/h2-console
  JDBC URL:  jdbc:h2:mem:postsdb
  Username:  sa
  Password:  (leave blank)
```

---

## How to Test — Step by Step in Postman

Once the app is running, follow this exact flow:

```
Step 1 — Fetch first page of posts (core assignment endpoint)
GET  http://localhost:8080/getPostsUploaded?page=0&size=20

Step 2 — Fetch same page again → this time served from CACHE (no DB hit)
GET  http://localhost:8080/getPostsUploaded?page=0&size=20

Step 3 — Fetch page 1 (a different cache key — triggers a fresh DB call)
GET  http://localhost:8080/getPostsUploaded?page=1&size=20

Step 4 — Clear the cache manually (simulates new posts being added)
POST http://localhost:8080/api/posts/cache/clear

Step 5 — Convenience endpoint: always returns page 0 / size 20
GET  http://localhost:8080/api/posts/all
```

The **CacheStatsScheduler** also runs automatically every 30 seconds —
you'll see hit count, miss count, and hit rate printing to the IntelliJ
console even without hitting any endpoint.

---

## Sample Response — GET /getPostsUploaded

```json
{
  "success": true,
  "message": "Posts fetched successfully",
  "data": {
    "posts": [
      {
        "id": 8,
        "postBy": "harsh",
        "postDt": "2024-09-15T17:00:00",
        "postDetails": "Solved a nasty DB timeout bug today using pagination + cache. Feels great!"
      }
    ],
    "currentPage": 0,
    "pageSize": 20,
    "totalPosts": 8,
    "totalPages": 1,
    "hasNextPage": false,
    "hasPreviousPage": false,
    "sortedBy": "post_dt DESC",
    "cacheStatus": "MISS"
  }
}
```

---

## What Makes This Stand Out

| Feature | What It Shows |
|---|---|
| `CacheStatsScheduler` in its own `scheduler/` package | Clean separation of concerns (mirrors Q2) |
| `ApiResponse<T>` generic wrapper | Professional API design pattern (same as Q2) |
| `POST /api/posts/cache/clear` endpoint | You understand cache invalidation — production-grade thinking |
| `@Index` on `post_dt` | DB-level optimization, not just application-level |
| `cacheStatus` field in response | Lets the client know if data came from cache or DB |
| `recordStats()` in CacheConfig | Real observability — hit rate visible in console |

---

*Built with Spring Boot 3.2.5 · Spring Data JPA · H2 · Caffeine Cache*
