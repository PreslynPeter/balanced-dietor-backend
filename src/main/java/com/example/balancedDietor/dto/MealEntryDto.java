package com.example.balancedDietor.dto;

public record MealEntryDto(Long id, String mealName, short mealSlot, String rawFoodDescription,
                           Double calories, Double protein, Double fibre) {}
