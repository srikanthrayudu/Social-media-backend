package com.pm.mediaservice.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class CacheConfiguration {

        @Bean
        public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
                // Default cache configuration
                RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                                .entryTtl(Duration.ofHours(1))
                                .serializeKeysWith(
                                                RedisSerializationContext.SerializationPair
                                                                .fromSerializer(new StringRedisSerializer()))
                                .serializeValuesWith(
                                                RedisSerializationContext.SerializationPair
                                                                .fromSerializer(RedisSerializer.json()))
                                .disableCachingNullValues();

                // Specific cache configurations
                Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

                // Reels cache - 30 minutes
                cacheConfigurations.put("reels",
                                defaultConfig.entryTtl(Duration.ofMinutes(30)));

                // Posts cache - 15 minutes
                cacheConfigurations.put("posts",
                                defaultConfig.entryTtl(Duration.ofMinutes(15)));

                // Public feed cache - 5 minutes
                cacheConfigurations.put("publicFeed",
                                defaultConfig.entryTtl(Duration.ofMinutes(5)));

                // User quota cache - 10 minutes
                cacheConfigurations.put("userQuota",
                                defaultConfig.entryTtl(Duration.ofMinutes(10)));

                // Trending content - 10 minutes
                cacheConfigurations.put("trending",
                                defaultConfig.entryTtl(Duration.ofMinutes(10)));

                return RedisCacheManager.builder(connectionFactory)
                                .cacheDefaults(defaultConfig)
                                .withInitialCacheConfigurations(cacheConfigurations)
                                .build();
        }
}
