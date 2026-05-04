package com.example.postsapi.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Configures Caffeine as the in-process cache provider.
 *
 * Why Caffeine over Redis here?
 *   Redis requires an external server to be running and configured.
 *   Caffeine is embedded inside the JVM — zero infrastructure, instant startup.
 *   For a single-node assignment demo, Caffeine is the correct choice.
 *   In a real multi-node deployment you would swap this bean for a
 *   RedisCacheManager so all app servers share one cache.
 *
 * Cache bucket: "postsCache"
 *   Key   = "page-size" string  (e.g. "0-20" for page 0, 20 rows)
 *   TTL   = 60 seconds          (stale pages are evicted automatically)
 *   Max   = 500 entries         (prevents unbounded heap growth)
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager("postsCache");
        manager.setCaffeine(
            Caffeine.newBuilder()
                    .expireAfterWrite(60, TimeUnit.SECONDS)   // refresh after 60 s
                    .maximumSize(500)                          // max 500 cached pages
                    .recordStats()                             // enables hit/miss stats
        );
        return manager;
    }
}
