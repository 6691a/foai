package kr.foai.service.oauth2;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import kr.foai.domain.oauth2.Oauth2Provider;
import kr.foai.domain.user.User;
import kr.foai.dto.security.Oauth2DTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class Oauth2TokenVerifierService {
    private final Oauth2UserService oAuth2UserService;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;


    public User getOrRegisterUser(
            Oauth2Provider provider,
            String idToken
    ) {
        Oauth2DTO.Oauth2UserInfo userInfo = switch (provider) {
            case GOOGLE -> googleIdTokenVerify(idToken);
            default -> throw new IllegalArgumentException("Unsupported OAuth2 provider: " + provider);
        };
        return oAuth2UserService.getOrCreateUser(userInfo);
    }


    private Oauth2DTO.Oauth2UserInfo googleIdTokenVerify(String idToken) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(),
                    GsonFactory.getDefaultInstance()
            )
                    .setAudience(List.of(googleClientId))
                    .build();

            GoogleIdToken googleIdToken = verifier.verify(idToken);

            if (googleIdToken == null) {
                throw new IllegalArgumentException("Invalid ID token");
            }

            Payload payload = googleIdToken.getPayload();

            String email = payload.getEmail();
            String userId = payload.getSubject();
            String name = (String) payload.get("name");
            String profileImage = (String) payload.get("picture");

            return new Oauth2DTO.Oauth2UserInfo(name, email, Oauth2Provider.GOOGLE, userId, profileImage);
        } catch (GeneralSecurityException | IOException e) {
            log.error("Error during Google ID token verification: {}", e.getMessage());
            throw new IllegalArgumentException("Failed to verify ID token", e);
        }
    }
}
