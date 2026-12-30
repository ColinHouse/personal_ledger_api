package com.wu.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TimeConfig {
    @Bean
    public Clock ledgerClock() {
        return Clock.system(ZoneId.of("Asia/Tokyo"));
    }
}
