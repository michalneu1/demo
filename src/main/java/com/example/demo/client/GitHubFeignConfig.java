package com.example.demo.client;

import feign.Logger;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class GitHubFeignConfig {
    @Bean
    Retryer retryer() {
        return new Retryer.Default(100, 1000, 3);
    }

    @Bean
    ErrorDecoder errorDecoder() {
        return new RetryableErrorDecoder();
    }
}
