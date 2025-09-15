package kr.foai.domain.user;


import jakarta.persistence.*;
import kr.foai.domain.AbstractSoftDeleteEntity;
import kr.foai.dto.user.UserDTO;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.NaturalId;

import java.io.Serializable;
import java.time.OffsetDateTime;

import static jakarta.persistence.EnumType.STRING;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "users",
        indexes = {
                @Index(name = "idx_user_email", columnList = "email"),
                @Index(name = "idx_user_nickname", columnList = "nickname"),
                @Index(name = "idx_deleted_at", columnList = "deletedAt"),
        }
)
public class User extends AbstractSoftDeleteEntity implements Serializable {
    @NaturalId
    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    @Embedded
    private Profile profile;

    @Embedded
    private Social social;

    @Enumerated(value = STRING)
    @Column(nullable = false, length = 10)
    private Role role;

    public static User register(
            String email,
            String nickname,
            String password,
            String profileImage
    ) {
        User user = new User();
        user.email = email;
        user.password = password;
        user.profile = new Profile(nickname, profileImage);
        user.role = Role.GUEST;
        return user;
    }

    public static User oauth2Register(
            UserDTO.Oauth2Register register
    ) {
        User user = new User();
        user.email = register.email();
        user.profile = register.profile();
        user.social = register.social();
        user.role = Role.GUEST;
        return user;
    }

    public void leave(OffsetDateTime deletedAt) {
        if (isDeleted()) {
            throw new IllegalStateException("User is already deleted");
        }
        setDeletedAt(deletedAt);
    }
}
