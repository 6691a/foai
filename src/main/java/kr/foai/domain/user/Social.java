package kr.foai.domain.user;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Enumerated;
import kr.foai.domain.oauth2.Oauth2Provider;

import java.io.Serializable;

import static jakarta.persistence.EnumType.STRING;

@Embeddable
public record Social(
        @Enumerated(value = STRING)
        Oauth2Provider provider,
        String providerId
) implements Serializable {
}
