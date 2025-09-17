package kr.foai.repository.meal;

import kr.foai.domain.meal.Meal;
import kr.foai.domain.meal.MealTime;
import kr.foai.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface MealRepository extends JpaRepository<Meal, Long> {
    Optional<Meal> findByUserAndCreatedAtBetweenAndTime(User user, OffsetDateTime start, OffsetDateTime end, MealTime time);
}