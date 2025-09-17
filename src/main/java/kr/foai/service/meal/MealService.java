package kr.foai.service.meal;

import kr.foai.domain.meal.Meal;
import kr.foai.domain.meal.MealImage;
import kr.foai.domain.meal.MealTime;
import kr.foai.domain.meal.NutritionInfo;
import kr.foai.domain.user.User;
import kr.foai.repository.meal.MealRepository;
import kr.foai.service.storage.StorageService;
import kr.foai.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;

import static java.util.Objects.requireNonNull;

@Service
@RequiredArgsConstructor
public class MealService {
    private final MealRepository mealRepository;
    private final StorageService storageService;
    private final UserService userService;

    public Meal getMeal(User user, LocalDate date, MealTime time) {
        var startOfDay = date.atStartOfDay().atZone(ZoneId.of("UTC")).toOffsetDateTime();
        var endOfDay = date.atTime(23, 59, 59).atZone(ZoneId.of("UTC")).toOffsetDateTime();

        return mealRepository.findByUserAndCreatedAtBetweenAndTime(user, startOfDay, endOfDay, time)
                .orElseThrow(() -> new NoSuchElementException("Meal not found for the given date and time"));
    }

    public Meal createMeal(User user, List<MultipartFile> images, MealTime time) {
        requireNonNull(images);
        requireNonNull(time);

        List<MealImage> mealImages = images.stream().map(image -> {
            String filePath = storageService.store("meals", image);
            return MealImage.upload(
                    filePath,
                    new NutritionInfo(
                            "Food Name",
                            BigDecimal.ZERO,
                            BigDecimal.ZERO,
                            BigDecimal.ZERO,
                            BigDecimal.ZERO,
                            BigDecimal.ZERO
                    )
            );
        }).toList();

        var meal = Meal.record(user, mealImages, time);

        return mealRepository.save(meal);
    }
}
