package kr.foai.dto.meal;

import jakarta.validation.constraints.NotNull;
import kr.foai.domain.meal.MealImage;
import kr.foai.domain.meal.MealTime;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public class MealDTO {
    public record MealResponse(
            Long id,
            OffsetDateTime createdAt,
            List<MealImage> images,
            MealTime time
    ) {
    }

    public record GetMealParam(
            @NotNull
            MealTime time,
            @NotNull
            LocalDate date
    ) {
    }

    public record CreateMealRequest(
            @NotNull
            List<MultipartFile> images,
            @NotNull
            MealTime time
    ) {
    }
}
