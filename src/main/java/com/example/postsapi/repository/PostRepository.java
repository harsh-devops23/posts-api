package com.example.postsapi.repository;

import com.example.postsapi.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Posts table.
 *
 * By extending JpaRepository we get a paginated findAll(Pageable) overload
 * for free — Spring Data translates it into:
 *
 *   SELECT * FROM posts ORDER BY post_dt DESC LIMIT ? OFFSET ?
 *
 * No manual SQL or ResultSet handling needed.
 */
@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    /**
     * Returns one page of posts.
     * The Sort embedded in Pageable controls the ORDER BY clause.
     *
     * @param pageable  Contains page index, page size, and sort direction
     * @return          Page object — includes rows + total count metadata
     */
    Page<Post> findAll(Pageable pageable);
}
