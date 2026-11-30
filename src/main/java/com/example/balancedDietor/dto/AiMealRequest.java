package com.example.balancedDietor.dto;

import java.util.List;

// Request DTO sent to Python
public class AiMealRequest {
    private String rawInput;

    public AiMealRequest(String rawInput) {
        this.rawInput = rawInput;
    }

    public String getRawInput() { return rawInput; }
    public void setRawInput(String rawInput) { this.rawInput = rawInput; }

       // Response DTO received from Python
    public class AiMealResponse {
        private List<FoodItem> items;
        private double totalCalories;
        private double totalProtein;
        private double totalFibre;

        // Getters and Setters
        public List<FoodItem> getItems() { return items; }
        public void setItems(List<FoodItem> items) { this.items = items; }
        public double getTotalCalories() { return totalCalories; }
        public void setTotalCalories(double totalCalories) { this.totalCalories = totalCalories; }
        public double getTotalProtein() { return totalProtein; }
        public void setTotalProtein(double totalProtein) { this.totalProtein = totalProtein; }
        public double getTotalFibre() { return totalFibre; }
        public void setTotalFibre(double totalFibre) { this.totalFibre = totalFibre; }
    }



 


}
