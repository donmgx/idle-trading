package com.idle.api.config;

import com.idle.api.client.fallback.ItemClientFallBackFactory;
import com.idle.common.utils.UserContext;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DefaultFeignConfig {

    @Bean
    public RequestInterceptor userInfoFeign() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate requestTemplate) {
                Long userId = UserContext.getUser();
                if (userId != null) {
                    requestTemplate.header("user-info", userId.toString());
                }
            }
        };
    }

    @Bean
    public ItemClientFallBackFactory itemClientFollBackFactory(){
        return new ItemClientFallBackFactory();
    }
}
