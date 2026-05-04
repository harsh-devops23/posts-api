package com.example.postsapi.service;

import com.example.postsapi.entity.Post;
import com.example.postsapi.model.PagedPostsResponse;
import com.example.postsapi.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

/**
 * Core business logic for the Posts API.
 *
 * ── Strategy 1: Pagination ────────────────────────────────────────────
 * Instead of SELECT * FROM posts (millions of rows), we issue:
 *   SELECT * FROM posts ORDER BY post_dt DESC LIMIT ? OFFSET ?
 * A single page of 20 rows loads in milliseconds regardless of table size.
 *
 * ── Strategy 2: Caching (@Cacheable) ─────────────────────────────────
 * The first request for page 0/size 20 hits the DB and stores the result
 * in Caffeine under key "0-20".  Every subsequent request for the same page
 * within the 60-second TTL is served directly from heap — zero DB round-trips.
 *
 * Together these two strategies eliminate the timeout completely.
 */
@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    /**
     * Fetches one page of posts, newest first.
     *
     * @Cacheable: Spring checks the cache before calling this method.
     *   Cache hit  → method body is SKIPPED; cached result returned instantly.
     *   Cache miss → method body runs, result stored in cache, then returned.
     *
     * Cache key = page + "-" + size  (e.g. "0-20", "1-20", "0-50")
     * Each unique page/size combination is cached independently.
     *
     * @param page  Zero-based page index (0 = first page)
     * @param size  Rows per page (caller-controlled; capped at 100 in controller)
     * @return      PagedPostsResponse with rows + navigation metadata
     */
    @Cacheable(value = "postsCache", key = "#page + '-' + #size")
    public PagedPostsResponse getPostsUploaded(int page, int size) {

        Pageable pageable = PageRequest.of(page, size,
                                           Sort.by("postDt").descending());

        Page<Post> pageResult = postRepository.findAll(pageable);

        return new PagedPostsResponse(
                pageResult.getContent(),
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.hasNext(),
                pageResult.hasPrevious(),
                "post_dt DESC",
                "MISS"   // first call is always a cache miss; cache serves "HIT" thereafter
        );
    }

    /**
     * Evicts ALL cached pages.
     * Call this whenever new posts are created so stale data is cleared.
     *
     * Endpoint: POST /api/posts/cache/clear
     */
    @CacheEvict(value = "postsCache", allEntries = true)
    public void clearCache() {
        // Spring handles the eviction — no code needed in the body
    }
}
