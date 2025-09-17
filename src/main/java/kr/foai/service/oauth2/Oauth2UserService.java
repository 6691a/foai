package kr.foai.service.oauth2;

import jakarta.transaction.Transactional;
import kr.foai.domain.user.User;
import kr.foai.dto.security.Oauth2DTO;
import kr.foai.dto.user.UserDTO;
import kr.foai.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class Oauth2UserService extends DefaultOAuth2UserService {
    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User;
        try {
            oAuth2User = super.loadUser(userRequest);
        } catch (OAuth2AuthenticationException ex) {
            log.error("Error loading OAuth2 user: {}", ex.getMessage());
            throw ex;
        }

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        var oauth2UserInfo = Oauth2DTO.Oauth2UserInfo.of(registrationId, attributes);

        var user = getOrCreateUser(oauth2UserInfo);
        return new Oauth2DTO.Oauth2UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                oAuth2User.getAttributes()
        );
    }

    public User getOrCreateUser(Oauth2DTO.Oauth2UserInfo oauth2UserInfo) {
        return userRepository.findByEmailAndDeletedAtIsNull(oauth2UserInfo.email())
                .orElseGet(() -> {
                    var oauth2Register = UserDTO.Oauth2Register.of(oauth2UserInfo);
                    User newUser = User.oauth2Register(oauth2Register);
                    return userRepository.save(newUser);
                });
    }
}
