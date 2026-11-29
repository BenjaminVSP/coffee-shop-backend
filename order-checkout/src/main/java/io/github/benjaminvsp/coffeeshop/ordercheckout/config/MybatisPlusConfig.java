package io.github.benjaminvsp.coffeeshop.ordercheckout.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration()
@MapperScan("io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper")
public class MybatisPlusConfig {
}
