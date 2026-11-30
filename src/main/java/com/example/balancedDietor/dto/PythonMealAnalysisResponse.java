package com.example.balancedDietor.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class PythonMealAnalysisResponse {

    private List<FoodItem> items;

    @JsonProperty("total_calories")
    private Double totalCalories;

    @JsonProperty("total_protein")
    private Double totalProtein;

    @JsonProperty("total_fibre")
    private Double totalFibre;
}