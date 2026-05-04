package com.example.postsapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the Posts API application.
 *
 * @EnableCaching  — activates Spring's @Cacheable proxy for PostService.
 * @EnableScheduling — activates the CacheStatsScheduler background task.
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
public class PostsApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PostsApiApplication.class, args);
    }
}
