package com.example.commentservice.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.core.convert.converter.Converter;
import java.util.Collection;
import java.util.List;

@Configuration
public class JwtConverterConfig {

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new Converter<Jwt, Collection<GrantedAuthority>>() {
            @Override
            public Collection<GrantedAuthority> convert(Jwt jwt) {
                System.out.println("DEBUG: JWT claims: " + jwt.getClaims());
                String role = jwt.getClaimAsString("role"); // lấy "READER" từ token
                if (role != null) {
                    return List.of(new SimpleGrantedAuthority("ROLE_" + role));
                }
                return List.of();
            }
        });
        return converter;
    }
}