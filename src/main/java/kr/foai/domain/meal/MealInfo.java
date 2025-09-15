package kr.foai.domain.meal;

import jakarta.persistence.Embeddable;

@Embeddable
public record MealInfo(
        String name
) {
}
