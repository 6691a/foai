package kr.foai.domain.meal;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import kr.foai.domain.AbstractSoftDeleteEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class MealImage extends AbstractSoftDeleteEntity {
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false,
            cascade = CascadeType.ALL
    )
    @JoinColumn(name = "meal_id")
    @Setter(AccessLevel.PROTECTED)
    @JsonBackReference
    private Meal meal;

    @Column(nullable = false)
    private String imageUrl;

    @Embedded
    private NutritionInfo nutritionInfo;

    @Embedded
    private MealInfo mealInfo;

    public static MealImage upload(String imageUrl, NutritionInfo nutritionInfo) {
        var mealImage = new MealImage();
        mealImage.imageUrl = imageUrl;
        mealImage.nutritionInfo = nutritionInfo;
        return mealImage;
    }
}
