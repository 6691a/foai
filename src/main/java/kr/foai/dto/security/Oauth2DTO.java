package kr.foai.dto.security;

import kr.foai.domain.oauth2.Oauth2Provider;
import kr.foai.domain.user.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.io.Serializable;
import java.util.Collection;
import java.util.Map;

import static java.util.Collections.singleton;

public class Oauth2DTO {
    public record Oauth2ProviderTokenRequest(
            Oauth2Provider provider,
            String idToken
    ) {
    }

    public record Oauth2UserInfo(
            String nickname,
            String email,
            Oauth2Provider provider,
            String providerId,
            String profileImage
    ) {
        public static Oauth2UserInfo of(String registrationId, Map<String, Object> attributes) throws OAuth2AuthenticationException {
            return switch (registrationId) {
                case "google" -> GoogleUserInfo(registrationId, attributes);
                default ->
                        throw new OAuth2AuthenticationException(String.format("Unsupported OAuth2 provider: %s", registrationId));
            };
        }

        private static Oauth2UserInfo GoogleUserInfo(String registrationId, Map<String, Object> attributes) {
            return new Oauth2UserInfo(
                    (String) attributes.get("name"),
                    (String) attributes.get("email"),
                    Oauth2Provider.valueOf(registrationId.toUpperCase()),
                    (String) attributes.get("sub"),
                    (String) attributes.get("picture")
            );
        }
    }

    public record Oauth2UserPrincipal(
            Long userId,  // User 객체 대신 ID만 저장
            String email, // 빠른 접근을 위한 email
            Role role,  // 권한 체크를 위한 role
            Map<String, Object> attributes
    ) implements OAuth2User, Serializable {
        @Override
        public Map<String, Object> getAttributes() {
            return attributes;
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return singleton(new SimpleGrantedAuthority(role.name()));
        }

        @Override
        public String getName() {
            return email;
        }
    }
}
