package com.tms.springbootconfigexample.config;

import java.util.List;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * CACHING TOPIC.
 *
 * {@code @EnableCaching} turns on Spring's caching ANNOTATIONS
 * ({@code @Cacheable}, {@code @CachePut}, {@code @CacheEvict} - used in
 * service/ProductService.java) by installing a proxy around beans that carry
 * them. Those annotations are backed by whichever {@link CacheManager} bean
 * is in the context - swapping the implementation below is the ONLY thing
 * that changes when you move this app from a laptop to a real cluster.
 *
 * <h2>Native / in-memory cache (what's wired up here)</h2>
 * {@link ConcurrentMapCacheManager} is Spring's simplest built-in
 * implementation - a plain {@code ConcurrentHashMap} per cache name, living
 * entirely on THIS JVM's heap. It has no TTL, no max size, and no eviction
 * policy beyond what you trigger explicitly with {@code @CacheEvict}. Good
 * enough for a single-instance dev setup; wrong for production.
 *
 * <h2>Why not in production - ties back to PHASE 5 (stateless architecture)</h2>
 * The moment you run more than one instance of this JAR behind a load
 * balancer (which is the entire point of being stateless), each instance
 * gets its OWN independent in-memory cache. Instance A might cache
 * "product 42 = $10", then someone updates the price via instance B -
 * instance A's cache is now silently WRONG and has no way to know that. A
 * real deployment needs a cache that lives OUTSIDE any single instance's
 * heap - typically Redis (distributed, shared by every instance, supports
 * TTL) - so that all instances see the same, consistent cached data. That
 * would mean swapping this bean for a {@code RedisCacheManager} built from a
 * {@code RedisConnectionFactory}; the {@code @Cacheable}/{@code @CachePut}/
 * {@code @CacheEvict} annotations in ProductService would not need to change
 * AT ALL - that's the whole value of coding against the Cache abstraction
 * instead of a specific cache library.
 *
 * <h2>Caffeine, the other common local option</h2>
 * If you need TTL/size-based eviction but still want a single-instance,
 * in-process cache (no Redis infrastructure to run), Caffeine
 * ({@code spring-boot-starter-cache} auto-configures a
 * {@code CaffeineCacheManager} automatically if the {@code caffeine}
 * dependency is on the classpath) is the standard middle ground - still not
 * shared across instances, but far more configurable than ConcurrentMapCacheManager.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String PRODUCTS_CACHE = "products";

    @Bean
    public CacheManager cacheManager() {
        // Pre-declaring cache names avoids "unknown cache" surprises and
        // documents, in one place, every distinct cache this app uses.
        ConcurrentMapCacheManager manager = new ConcurrentMapCacheManager();
        manager.setCacheNames(List.of(PRODUCTS_CACHE));
        return manager;
    }
}
