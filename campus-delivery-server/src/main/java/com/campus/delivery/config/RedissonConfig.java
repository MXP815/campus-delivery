package com.campus.delivery.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {

    @Value("${spring.redis.host:localhost}")
    private String host;

    @Value("${spring.redis.port:6379}")
    private String port;

    @Value("${spring.redis.password:}")
    private String password;

    @Bean
    public RedissonClient redissonClient() {
        try {
            Config config = new Config();
            String addr = "redis://" + host + ":" + port;
            if (password != null && !password.isEmpty()) {
                config.useSingleServer().setAddress(addr).setPassword(password);
            } else {
                config.useSingleServer().setAddress(addr);
            }
            return Redisson.create(config);
        } catch (Exception e) {
            System.out.println("Redisson初始化失败，分布式锁功能将不可用: " + e.getMessage());
            return null;
        }
    }
}
