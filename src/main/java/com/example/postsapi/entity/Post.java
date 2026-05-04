package com.example.postsapi.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity  →  POSTS table
 *
 * Columns match the assignment spec exactly:
 *   id           – auto-generated primary key
 *   post_by      – username of the person who uploaded the post
 *   post_dt      – timestamp of the upload
 *   post_details – the post body / content
 *
 * The @Index on post_dt is the first performance fix:
 * Without it, every ORDER BY post_dt forces a full table scan.
 * With it, the DB uses an index scan — orders of magnitude faster
 * on a large social-network dataset.
 */
@Entity
@Table(
    name = "posts",
    indexes = @Index(name = "idx_posts_post_dt", columnList = "post_dt")
)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "post_by", nullable = false)
    private String postBy;

    @Column(name = "post_dt", nullable = false)
    private LocalDateTime postDt;

    @Column(name = "post_details", nullable = false, length = 2000)
    private String postDetails;

    // ── Constructors ───────────────────────────────────────────────────

    public Post() {}

    public Post(String postBy, LocalDateTime postDt, String postDetails) {
        this.postBy      = postBy;
        this.postDt      = postDt;
        this.postDetails = postDetails;
    }

    // ── Getters ────────────────────────────────────────────────────────

    public Long getId()              { return id; }
    public String getPostBy()        { return postBy; }
    public LocalDateTime getPostDt() { return postDt; }
    public String getPostDetails()   { return postDetails; }
}
