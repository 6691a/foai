package kr.foai.domain.meal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public record NutritionInfo(
        String foodName,
        /*
         * 1회 제공량
         * 최대값: 99999.99 (정수 7자리, 소수 2자리)
         * 단위: g(그램)
         */
        @Column(precision = 7, scale = 2)
        BigDecimal servingSize,
        /*
         * 1회 제공량 당 열량
         * 최대값: 99999.99 (정수 7자리, 소수 2자리)
         * 단위: kcal(킬로칼로리)
         */
        @Column(precision = 7, scale = 2)
        BigDecimal calorie,
        /*
         * 1회 제공량 당 탄수화물
         * 최대값: 99999.99 (정수 7자리, 소수 2자리)
         * 단위: g(그램)
         */
        @Column(precision = 7, scale = 2)
        BigDecimal carbohydrate,
        /*
         * 1회 제공량 당 단백질
         * 최대값: 99999.99 (정수 7자리, 소수 2자리)
         * 단위: g(그램)
         */
        @Column(precision = 7, scale = 2)
        BigDecimal protein,
        /*
         * 1회 제공량 당 지방
         * 최대값: 99999.99 (정수 7자리, 소수 2자리)
         * 단위: g(그램)
         */
        @Column(precision = 7, scale = 2)
        BigDecimal fat
) {
}
