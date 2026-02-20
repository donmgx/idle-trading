package com.idle.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.AntPathMatcher;

@Configuration
public class GatewayConfig {
    @Bean
    public AntPathMatcher antPathMather(){
        return new AntPathMatcher();
    }
}
