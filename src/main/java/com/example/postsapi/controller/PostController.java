package com.example.postsapi.controller;

import com.example.postsapi.model.ApiResponse;
import com.example.postsapi.model.PagedPostsResponse;
import com.example.postsapi.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller — Posts API
 *
 * Three endpoints, mirroring the Q2 controller's clean 3-endpoint design:
 *
 *   1. GET  /getPostsUploaded              ← core assignment endpoint (paginated + cached)
 *   2. GET  /api/posts/all                 ← fetch all posts (paginated, first 20)
 *   3. POST /api/posts/cache/clear         ← manual cache eviction (demo tool)
 *
 * All responses are wrapped in ApiResponse<T> — the same standardized envelope
 * used in Q2's DeviceController, so the JSON shape is always consistent.
 */
@RestController
public class PostController {

    @Autowired
    private PostService postService;

    // ── Endpoint 1: Core Assignment Endpoint ──────────────────────────────────
    /**
     * Matches the exact URL from the assignment:
     *   GET http://localhost:8080/getPostsUploaded?page=0&size=20
     *
     * Defaults: page=0 (first page), size=20 rows per page.
     * Size is capped at 100 inside the service to prevent memory pressure
     * even if a client sends a very large value.
     *
     * The returned JSON includes:
     *   posts          – the current page's rows
     *   currentPage    – 0-based index of this page
     *   pageSize       – rows on this page
     *   totalPosts     – total rows in the DB (for "Showing X of Y" UI)
     *   totalPages     – how many pages exist at this size
     *   hasNextPage    – true if there is a next page
     *   hasPreviousPage– true if there is a previous page
     *   sortedBy       – always "post_dt DESC" (newest first)
     *   cacheStatus    – "MISS" on first call, then Spring serves from cache
     */
    @GetMapping("/getPostsUploaded")
    public ResponseEntity<ApiResponse<PagedPostsResponse>> getPostsUploaded(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        if (size > 100) size = 100;   // safety cap

        PagedPostsResponse response = postService.getPostsUploaded(page, size);

        return ResponseEntity.ok(
                ApiResponse.ok("Posts fetched successfully", response));
    }

    // ── Endpoint 2: Convenience — first 20 posts ──────────────────────────────
    /**
     * Quick-access endpoint that always returns page 0 with 20 rows.
     * Useful for dashboard previews or smoke-testing the API.
     *
     *   GET http://localhost:8080/api/posts/all
     */
    @GetMapping("/api/posts/all")
    public ResponseEntity<ApiResponse<PagedPostsResponse>> getAllPosts() {

        PagedPostsResponse response = postService.getPostsUploaded(0, 20);

        return ResponseEntity.ok(
                ApiResponse.ok("All posts fetched (page 0, size 20)", response));
    }

    // ── Endpoint 3: Cache eviction (demo tool) ────────────────────────────────
    /**
     * Clears every entry from postsCache.
     * Use this after inserting new posts so the next GET fetches fresh data.
     *
     * Equivalent of Q2's simulateBatchChange — a utility endpoint that
     * lets you interact with the system's internal state during testing.
     *
     *   POST http://localhost:8080/api/posts/cache/clear
     */
    @PostMapping("/api/posts/cache/clear")
    public ResponseEntity<ApiResponse<String>> clearCache() {
        postService.clearCache();
        return ResponseEntity.ok(
                ApiResponse.ok("postsCache cleared — next GET will hit the DB", null));
    }
}
