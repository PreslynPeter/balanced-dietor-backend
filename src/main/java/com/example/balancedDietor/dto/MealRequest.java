package com.example.balancedDietor.dto;

import java.math.BigDecimal;
import java.util.List;


import com.example.balancedDietor.model.MealSlot;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MealRequest {
    
    private String mealName;
    private String rawFoodDescription;
    private List<MealItemDto> items;
    private MealSlot mealSlot; // Users can pass "Lunch" or "BREAKFAST" in JSON

    @Getter
    @Setter
    public static class MealItemDto {
        private String foodName;
        private BigDecimal quantityGrams;
        private BigDecimal caloriesPer100g;
        private BigDecimal proteinPer100g;
        private BigDecimal fibrePer100g;
       
    }
}