package kr.foai.controller.meal;


import jakarta.validation.Valid;
import kr.foai.domain.meal.Meal;
import kr.foai.domain.user.User;
import kr.foai.dto.meal.MealDTO;
import kr.foai.response.BaseResponse;
import kr.foai.security.annotation.LoginUser;
import kr.foai.service.meal.MealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/v1/meals")
public class MealController {
    private final MealService mealService;

    @GetMapping
    public BaseResponse<MealDTO.MealResponse> getMeal(
            @LoginUser User user,
            @Valid @ModelAttribute MealDTO.GetMealParam param
    ) {
        Meal meal = mealService.getMeal(user, param.date(), param.time());

        return BaseResponse.success(new MealDTO.MealResponse(
                meal.getId(),
                meal.getCreatedAt(),
                meal.getImages(),
                meal.getTime()
        ));
    }

    @PostMapping
    public BaseResponse<MealDTO.MealResponse> createMeal(
            @LoginUser User user,
            @Valid @ModelAttribute MealDTO.CreateMealRequest body
    ) {
        var meal = mealService.createMeal(user, body.images(), body.time());
        return BaseResponse.success(
                new MealDTO.MealResponse(
                        meal.getId(),
                        meal.getCreatedAt(),
                        meal.getImages(),
                        meal.getTime()
                )
        );
    }
}
