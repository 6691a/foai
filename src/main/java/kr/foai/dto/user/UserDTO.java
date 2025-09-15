package kr.foai.dto.user;


import kr.foai.domain.user.Profile;
import kr.foai.domain.user.Role;
import kr.foai.domain.user.Social;
import kr.foai.domain.user.User;
import kr.foai.dto.security.Oauth2DTO;

import static java.util.UUID.randomUUID;

public class UserDTO {

    public record UserProfileResponse(
            Long id,
            String email,
            String nickname,
            String profileImage,
            Role role
    ) {
        public static UserProfileResponse of(User user) {
            return new UserProfileResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getEmail(),
                    user.getProfile().profileImage(),
                    user.getRole()
            );
        }
    }

    public record Oauth2Register(
            String email,
            Profile profile,
            Social social
    ) {
        public static Oauth2Register of(Oauth2DTO.Oauth2UserInfo oauth2UserInfo) {
            var nickname = String.format("%s_%s", oauth2UserInfo.nickname(), randomUUID().toString().substring(0, 8));
            return new Oauth2Register(
                    oauth2UserInfo.email(),
                    new Profile(nickname, oauth2UserInfo.profileImage()),
                    new Social(oauth2UserInfo.provider(), oauth2UserInfo.providerId())
            );
        }
    }
}
