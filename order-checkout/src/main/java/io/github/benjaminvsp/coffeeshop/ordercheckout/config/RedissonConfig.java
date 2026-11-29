package io.github.benjaminvsp.coffeeshop.ordercheckout.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient(
            @Value("${app.redis.address}") String address,
            @Value("${app.redis.password:}") String password,
            @Value("${app.redis.database:0}") int database) {

        Config config = new Config();
        config.useSingleServer()
                .setAddress(address)
                .setDatabase(database);

        if (!password.isBlank()) {
            config.setPassword(password);
        }

        return Redisson.create(config);
    }
}
