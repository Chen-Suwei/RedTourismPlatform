package com.example.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // 使用 RedisSerializer.json() 静态方法创建 JSON 序列化器
        RedisSerializer<Object> jsonSerializer = RedisSerializer.json();

        // key 使用 String 序列化
        template.setKeySerializer(RedisSerializer.string());
        template.setValueSerializer(jsonSerializer);

        // Hash 的 key 使用 String 序列化
        template.setHashKeySerializer(RedisSerializer.string());
        template.setHashValueSerializer(jsonSerializer);

        return template;
    }
}