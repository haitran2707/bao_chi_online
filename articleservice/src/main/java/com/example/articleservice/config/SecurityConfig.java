package com.example.articleservice.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

@Configuration
@EnableMethodSecurity // Cho phép dùng @PreAuthorize
public class SecurityConfig {

    /**
     * Cấu hình phân quyền cho từng endpoint.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Tắt CSRF cho API REST
            .authorizeHttpRequests(auth -> auth
            .requestMatchers("/categories/**").permitAll() // Quản lý danh mục
            .requestMatchers("/categories/*/articles/**").permitAll() // Xem bài theo danh mục
            .requestMatchers("/articles/*/blocks/**").hasAnyRole("AUTHOR", "EDITOR", "EXPERT") // Quản lý nội dung khối bài
            .requestMatchers("/article-tags/**").hasAnyRole("AUTHOR", "EDITOR", "EXPERT") // Gán tag cho bài viết
            .requestMatchers("/related-articles/**").hasAnyRole("CLIENT", "AUTHOR", "EXPERT") // Gợi ý bài viết
            .requestMatchers("/tags/**").hasAnyRole("CHIEF_EDITOR", "EDITOR") // Quản lý tag
            .anyRequest().permitAll() // cho phép các request khác
            )
            // Kích hoạt xác thực bằng JWT token
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );

        return http.build();
    }

    /**
     * Cấu hình chuyển đổi role trong JWT -> ROLE_xxx cho Spring Security hiểu.
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_"); // thêm prefix ROLE_
        grantedAuthoritiesConverter.setAuthoritiesClaimName("role"); // tên field trong JWT chứa role

        JwtAuthenticationConverter jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return jwtConverter;
    }
    
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.secret-key}") String secretKey) {
        SecretKeySpec secretKeySpec =
                new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(secretKeySpec).build();
    }
}