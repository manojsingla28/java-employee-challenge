package com.reliaquest.api.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableCaching
public class CacheConfig {

    @Value("${cache.employee.ttl-minutes:10}")
    private int employeeCacheTtl;

    @Value("${cache.employee.max-size:50}")
    private int employeeCacheMaxSize;

    @Value("${cache.employee-list.ttl-minutes:5}")
    private int employeeListCacheTtl;

    @Value("${cache.employee-list.max-size:100}")
    private int employeeListCacheMaxSize;

    public static final String EMPLOYEE_CACHE = "employees";
    public static final String EMPLOYEE_LIST_CACHE = "employeeList";
    public static final String EMPLOYEE_SEARCH_CACHE = "employeeSearch";
    public static final String HIGHEST_SALARY_CACHE = "highestSalary";
    public static final String TOP_EARNERS_CACHE = "topEarners";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                EMPLOYEE_CACHE, EMPLOYEE_LIST_CACHE, EMPLOYEE_SEARCH_CACHE, HIGHEST_SALARY_CACHE, TOP_EARNERS_CACHE);

        cacheManager.registerCustomCache(EMPLOYEE_CACHE, buildEmployeeCache());
        cacheManager.registerCustomCache(EMPLOYEE_LIST_CACHE, buildEmployeeListCache());
        cacheManager.registerCustomCache(EMPLOYEE_SEARCH_CACHE, buildSearchCache());
        cacheManager.registerCustomCache(HIGHEST_SALARY_CACHE, buildStatsCache());
        cacheManager.registerCustomCache(TOP_EARNERS_CACHE, buildStatsCache());

        return cacheManager;
    }

    /**
     * Cache for individual employees - longer TTL, larger size
     * Used for frequently accessed individual employee records
     */
    private com.github.benmanes.caffeine.cache.Cache<Object, Object> buildEmployeeCache() {
        return Caffeine.newBuilder()
                .expireAfterWrite(employeeCacheTtl, TimeUnit.MINUTES)
                .maximumSize(employeeCacheMaxSize)
                .recordStats()
                .evictionListener(
                        (key, value, cause) -> log.debug("Evicted from employee cache: key={}, cause={}", key, cause))
                .build();
    }

    /**
     * Cache for employee lists - shorter TTL, smaller size
     * Used for getAllEmployees() which changes frequently
     */
    private com.github.benmanes.caffeine.cache.Cache<Object, Object> buildEmployeeListCache() {
        return Caffeine.newBuilder()
                .expireAfterWrite(employeeListCacheTtl, TimeUnit.MINUTES)
                .maximumSize(employeeListCacheMaxSize)
                .recordStats()
                .build();
    }

    /**
     * Cache for search results - LRU eviction for most common searches
     */
    private com.github.benmanes.caffeine.cache.Cache<Object, Object> buildSearchCache() {
        return Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .maximumSize(500) // Cache up to 500 different search queries
                .recordStats()
                .build();
    }

    /**
     * Cache for computed statistics - shorter TTL as they depend on full dataset
     */
    private com.github.benmanes.caffeine.cache.Cache<Object, Object> buildStatsCache() {
        return Caffeine.newBuilder()
                .expireAfterWrite(3, TimeUnit.MINUTES)
                .maximumSize(10)
                .recordStats()
                .build();
    }
}
