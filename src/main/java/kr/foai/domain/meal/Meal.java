package kr.foai.domain.meal;

import jakarta.persistence.*;
import kr.foai.domain.AbstractSoftDeleteEntity;
import kr.foai.domain.user.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.EnumType.STRING;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        indexes = {
                @Index(name = "idx_meal_user_time_created_at", columnList = "user_id, time, createdAt")
        }
)
public class Meal extends AbstractSoftDeleteEntity {
    private static final int MAX_IMAGE_COUNT = 4;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "meal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MealImage> images = new ArrayList<>();

    @Enumerated(value = STRING)
    private MealTime time;

    public static Meal record(User user, List<MealImage> images, MealTime time) {
        Meal meal = new Meal();
        meal.user = user;
        meal.time = time;

        if (images.size() > MAX_IMAGE_COUNT) {
            throw new IllegalArgumentException("A meal can have up to " + MAX_IMAGE_COUNT + " images.");
        }

        images.forEach(meal::addImage);

        return meal;
    }

    public void addImage(MealImage image) {
        this.images.add(image);
        image.setMeal(this);
    }
}
