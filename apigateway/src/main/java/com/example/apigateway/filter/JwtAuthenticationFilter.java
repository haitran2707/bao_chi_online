package com.example.apigateway.filter;

import com.example.apigateway.config.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import java.util.Set;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;

    // Các nhóm role
    private static final Set<String> ADMIN_ROLES = Set.of("CHIEF_EDITOR");
    private static final Set<String> CLIENT_ROLES = Set.of("READER");
    private static final Set<String> AUTHOR_ROLES = Set.of("EDITOR", "CHIEF_EDITOR", "AUTHOR");
    private static final Set<String> MEDIA_ROLES = Set.of("EDITOR", "CHIEF_EDITOR", "EXPERT","AUTHOR");
    private static final Set<String> COMMENT_ROLES = Set.of( "CHIEF_EDITOR", "READER");

    // Các nhóm role trong article service
    private static final Set<String> CATEGORY_ROLES = Set.of("CHIEF_EDITOR", "EDITOR", "CLIENT", "AUTHOR", "EXPERT");
    private static final Set<String> CATEGORY_ARTICLE_ROLES = Set.of("CHIEF_EDITOR", "EDITOR", "CLIENT", "AUTHOR", "EXPERT");
    private static final Set<String> BLOCK_ROLES = Set.of("AUTHOR", "EXPERT", "EDITOR");
    private static final Set<String> ARTICLE_TAG_ROLES = Set.of("AUTHOR", "EXPERT", "EDITOR");
    private static final Set<String> RELATED_ARTICLE_ROLES = Set.of("CLIENT", "AUTHOR", "EXPERT");
    private static final Set<String> TAG_ROLES = Set.of("CHIEF_EDITOR", "EDITOR");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        //  Public endpoints
        if (path.startsWith("/auth/login") || path.startsWith("/auth/oauth2")) {
            return chain.filter(exchange);
        }

        //  Kiểm tra Authorization header
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = jwtUtil.extractAllClaims(token);
            String username = claims.getSubject();
            String role = claims.get("role", String.class);

            System.out.println("===> username: " + username + ", role: " + role + ", path: " + path);

            //  Check quyền theo route
            if (path.startsWith("/admin") && !ADMIN_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/client") && !CLIENT_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/authors") && !AUTHOR_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/media") && !MEDIA_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/comments") && !COMMENT_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            // Article Service endpoint checks
            if (path.startsWith("/categories/") && path.contains("/articles") && !CATEGORY_ARTICLE_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/categories") && !path.contains("/articles") && !CATEGORY_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/articles") && path.contains("/blocks") && !BLOCK_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/article-tags") && !ARTICLE_TAG_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/related-articles") && !RELATED_ARTICLE_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            if (path.startsWith("/tags") && !TAG_ROLES.contains(role)) {
                return reject(exchange, HttpStatus.FORBIDDEN);
            }

            // Forward request kèm thông tin user
            ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
                    .header("X-User-Name", username)
                    .header("X-User-Role", role)
                    .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1; // chạy trước filter khác
    }
}