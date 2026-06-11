package com.example.commentservice.config;

import java.nio.charset.StandardCharsets;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableMethodSecurity // để dùng @PreAuthorize
public class SecurityConfig {

    private final JwtAuthenticationConverter jwtAuthenticationConverter;

    public SecurityConfig(JwtAuthenticationConverter jwtAuthenticationConverter) {
        this.jwtAuthenticationConverter = jwtAuthenticationConverter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // tắt CSRF cho REST API
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // cho phép GET comment không cần token
                .requestMatchers(HttpMethod.GET, "/comments/**").permitAll()
                // các request khác bắt buộc có token
                .anyRequest().authenticated()
            )
            // bật JWT resource server
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                .authenticationEntryPoint((request, response, authException) -> {
                    // Cho phép GET public
                    if (request.getMethod().equals("GET") && request.getRequestURI().startsWith("/comments")) {
                        return; 
                    }
                    String authHeader = request.getHeader("Authorization");
                    response.setContentType("application/json");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    if (authHeader == null) {
                        response.getWriter().write("{\"error\":\"Missing Authorization header\"}");
                    } else if (!authHeader.startsWith("Bearer ")) {
                        response.getWriter().write("{\"error\":\"Invalid Authorization format. Expected 'Bearer <token>'\"}");
                    } else {
                        response.getWriter().write("{\"error\":\"Invalid or expired JWT token\"}");
                    }
                })
            );

        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret) {
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"); 
        return NimbusJwtDecoder.withSecretKey(secretKey).build();
    }
}