package com.yahabibi.infrastructure.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!nodb")
@MapperScan("com.yahabibi.infrastructure.persistence.mapper")
public class MybatisPlusConfig {
}
