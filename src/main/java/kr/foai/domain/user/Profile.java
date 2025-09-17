package kr.foai.domain.user;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.annotations.NaturalId;


@Embeddable
public record Profile(
        @NaturalId
        @Column(unique = true, nullable = false)
        String nickname,

        String profileImage
) {
}
