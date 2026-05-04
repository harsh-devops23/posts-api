package com.example.postsapi.scheduler;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Background scheduler that logs cache performance statistics every 30 seconds.
 *
 * This mirrors the role of DeviceConfigScheduler from Q2 — a @Scheduled
 * component that runs autonomously in the background without any HTTP trigger.
 *
 * What it logs to the console:
 *   • Hit count  — requests served from cache (no DB hit)
 *   • Miss count — requests that reached the DB
 *   • Hit rate   — percentage of requests saved from going to DB
 *   • Eviction count — pages expired and removed from cache
 *
 * In a production system these metrics would be exported to Prometheus/Grafana.
 * Here they print to the IntelliJ console so you can observe the cache working
 * without hitting any API endpoint.
 */
@Component
public class CacheStatsScheduler {

    private static final Logger log = LoggerFactory.getLogger(CacheStatsScheduler.class);

    @Autowired
    private CacheManager cacheManager;

    /**
     * Runs every 30 seconds — same interval as Q2's DeviceConfigScheduler.
     * fixedDelay means the 30-second countdown starts AFTER the previous
     * execution finishes, preventing overlapping runs.
     */
    @Scheduled(fixedDelay = 30_000)
    public void logCacheStats() {

        org.springframework.cache.Cache springCache =
                cacheManager.getCache("postsCache");

        if (springCache instanceof CaffeineCache caffeineCache) {
            Cache<Object, Object> nativeCache = caffeineCache.getNativeCache();
            CacheStats stats = nativeCache.stats();

            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.info("[CacheStats] postsCache — snapshot every 30 s");
            log.info("  Hit count     : {}", stats.hitCount());
            log.info("  Miss count    : {}", stats.missCount());
            log.info("  Hit rate      : {}%", String.format("%.1f", stats.hitRate() * 100));
            log.info("  Eviction count: {}", stats.evictionCount());
            log.info("  Cached entries: {}", nativeCache.estimatedSize());
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        }
    }
}
