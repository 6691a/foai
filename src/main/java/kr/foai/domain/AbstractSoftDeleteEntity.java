package kr.foai.domain;

import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@MappedSuperclass
public abstract class AbstractSoftDeleteEntity extends AbstractEntity {
    @Setter
    private OffsetDateTime deletedAt;

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
