package com.example.postsapi.model;

import com.example.postsapi.entity.Post;
import java.util.List;

/**
 * Structured payload returned by getPostsUploaded().
 *
 * Instead of dumping a raw Spring Page object to the client (which carries
 * internal Hibernate metadata they don't need), we project only the fields
 * that matter for the consumer.
 *
 * Mirrors the assignment endpoint intent while giving the client everything
 * needed to build "Page X of Y" navigation in the UI.
 */
public class PagedPostsResponse {

    private List<Post> posts;
    private int currentPage;
    private int pageSize;
    private long totalPosts;
    private int totalPages;
    private boolean hasNextPage;
    private boolean hasPreviousPage;
    private String sortedBy;
    private String cacheStatus;   // "HIT" or "MISS" — useful for debugging

    // ── Constructor ────────────────────────────────────────────────────

    public PagedPostsResponse(List<Post> posts, int currentPage, int pageSize,
                               long totalPosts, int totalPages,
                               boolean hasNextPage, boolean hasPreviousPage,
                               String sortedBy, String cacheStatus) {
        this.posts           = posts;
        this.currentPage     = currentPage;
        this.pageSize        = pageSize;
        this.totalPosts      = totalPosts;
        this.totalPages      = totalPages;
        this.hasNextPage     = hasNextPage;
        this.hasPreviousPage = hasPreviousPage;
        this.sortedBy        = sortedBy;
        this.cacheStatus     = cacheStatus;
    }

    // ── Getters ────────────────────────────────────────────────────────

    public List<Post> getPosts()        { return posts; }
    public int getCurrentPage()         { return currentPage; }
    public int getPageSize()            { return pageSize; }
    public long getTotalPosts()         { return totalPosts; }
    public int getTotalPages()          { return totalPages; }
    public boolean isHasNextPage()      { return hasNextPage; }
    public boolean isHasPreviousPage()  { return hasPreviousPage; }
    public String getSortedBy()         { return sortedBy; }
    public String getCacheStatus()      { return cacheStatus; }
}
