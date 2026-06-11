package com.example.userservice.service;

import com.example.userservice.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserService userService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // Google trả về sub (ID), email, name, picture
        String externalId = oAuth2User.getAttribute("sub");
        String email = oAuth2User.getAttribute("email");
        String fullName = oAuth2User.getAttribute("name");
        String avatarUrl = oAuth2User.getAttribute("picture");

        // Đồng bộ user vào DB (mặc định ROLE_READER)
        User user = userService.createOrUpdateOAuth2User(
                externalId,
                email,
                fullName,
                avatarUrl,
                User.Provider.GOOGLE
        );

        // Authorities = role từ DB (nếu DB đã có thì dùng, nếu chưa thì default READER)
        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().name());

        return new DefaultOAuth2User(
                List.of(authority),
                oAuth2User.getAttributes(),
                "sub" // Google dùng "sub" làm key ID
        );
    }
}