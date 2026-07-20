package com.shop.common;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Shared application beans.
 */
@Configuration
public class AppConfig {

    /** Single source of time — convenient to swap out in tests. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
