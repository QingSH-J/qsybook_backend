package com.example.qsybooks.config;

// Spring 缓存核心包
// Spring 缓存核心包
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Caffeine;


@Configuration
@EnableCaching
public class CahceConfig {
    @Bean
    public CaffeineCacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .initialCapacity(100) // 初始缓存空间大小
            .maximumSize(500) // 最大缓存空间大小
            .expireAfterAccess(10, TimeUnit.MINUTES) // 最后一次写入或访问后10分钟过期
            ); 
        cacheManager.setCacheNames(Arrays.asList(
            "users", "userByEmail", "userByUsername"
        ));
        return cacheManager;
    }
}
