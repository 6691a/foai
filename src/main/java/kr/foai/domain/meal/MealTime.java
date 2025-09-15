package kr.foai.domain.meal;

import lombok.Getter;

@Getter
public enum MealTime {
    BREAKFAST("breakfast"),
    MORNING_SNACK("morning snack"),
    LUNCH("lunch"),
    AFTERNOON_SNACK("afternoon snack"),
    DINNER("dinner"),
    EVENING_SNACK("evening snack");

    private final String description;

    MealTime(String description) {
        this.description = description;
    }
}
