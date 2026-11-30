package com.example.balancedDietor.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FoodItem {
    
   @JsonProperty("food_name")
    private String foodName;
    @JsonProperty("quantity_grams")
    private double quantityGrams;
    private double calories;
    private double protein;
    private double fibre;

    // Getters and Setters
    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }
    public double getQuantityGrams() { return quantityGrams; }
    public void setQuantityGrams(double quantityGrams) { this.quantityGrams = quantityGrams; }
    public double getCalories() { return calories; }
    public void setCalories(double calories) { this.calories = calories; }
    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }
    public double getFibre() { return fibre; }
    public void setFibre(double fibre) { this.fibre = fibre; }
}