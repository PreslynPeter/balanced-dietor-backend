package com.example.balancedDietor.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "meal_entries", schema = "public")
public class MealEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Matches bigserial
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "daily_log_id", nullable = false)
    private DailyLog dailyLog;

    
    @Column(name = "meal_slot")
    private short mealSlot;

    @Column(name = "meal_name", length = 100)
    private String mealName;

    private Double calories = 0.0;
    private Double protein;
    private Double fibre;

    @Column(name = "raw_food_description", columnDefinition = "text")
    private String rawFoodDescription;

    public MealEntry() {}

}
