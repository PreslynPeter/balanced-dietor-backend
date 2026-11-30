package com.example.balancedDietor.dto;

import java.util.List;
import com.example.balancedDietor.model.MealEntry;

public class MealDetailResponse {
    private Long id;
    private String mealName;
    private short mealSlot;
    private double calories;
    private Double protein;
    private Double fibre;
    private List<FoodItem> items;

    public MealDetailResponse(MealEntry mealEntry, List<FoodItem> items) {
        this.id = mealEntry.getId();
        this.mealName = mealEntry.getMealName();
        this.mealSlot = mealEntry.getMealSlot();
        this.calories = mealEntry.getCalories();
        this.protein = mealEntry.getProtein();
        this.fibre = mealEntry.getFibre();
        this.items = items;
    }

    // Getters
    public Long getId() { return id; }
    public String getMealName() { return mealName; }
    public Integer getMealSlot() { return (int) mealSlot; }
    public double getCalories() { return calories; }
    public Double getProtein() { return protein; }
    public Double getFibre() { return fibre; }
    public List<FoodItem> getItems() { return items; }
}