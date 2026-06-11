package com.example.articleservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import lombok.extern.slf4j.Slf4j;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class FeignAuthorClientConfig {
    @Bean
    public RequestInterceptor requestInterceptor() {
        return (RequestTemplate template) -> {
            try {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication instanceof JwtAuthenticationToken jwtAuth) {
                    String token = jwtAuth.getToken().getTokenValue();
                    template.header("Authorization", "Bearer " + token);
                    log.debug("Forwarded JWT token to Feign request → {}", token.substring(0, 15) + "...(truncated)");
                } else if (authentication != null) {
                    log.debug("Authentication type is not JWT: {}", authentication.getClass().getSimpleName());
                } else {
                    log.warn("No authentication found → Feign call will not include token");
                }

            } catch (Exception ex) {
                log.error("Failed to attach JWT token to Feign request: {}", ex.getMessage());
            }
        };
    }
}
