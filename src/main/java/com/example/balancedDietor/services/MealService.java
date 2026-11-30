package com.example.balancedDietor.services;

import com.example.balancedDietor.dto.MealDetailResponse;
import com.example.balancedDietor.dto.PythonMealAnalysisResponse;
import com.example.balancedDietor.model.DailyLog;
import com.example.balancedDietor.model.MealEntry;
import com.example.balancedDietor.model.MealSlot;
import com.example.balancedDietor.repository.DailyLogRepository;
import com.example.balancedDietor.repository.UserRepository;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Service
public class MealService {

    private final RestClient pythonAiRestClient;
    
    private final DailyLogRepository dailyLogRepository;
    private final UserRepository userRepository;

    // Single unified constructor for Spring dependency injection
    public MealService( 
                   DailyLogRepository dailyLogRepository, 
                   UserRepository userRepository, 
                   RestClient pythonAiRestClient) {
        
        this.dailyLogRepository = dailyLogRepository;
        this.userRepository = userRepository;
        this.pythonAiRestClient = pythonAiRestClient;
    }

    

@Transactional
public MealDetailResponse processAndSaveMeal(UUID userId, String rawFoodDescription, String mealName) {
    if (userId == null) {
        throw new IllegalArgumentException("UserId cannot be null! Check Postman request body.");
    }
    
    // 1. Call Python FastAPI AI worker (/parse-meal)
    PythonMealAnalysisResponse aiResponse = pythonAiRestClient.post()
            .uri("/parse-meal")
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("raw_input", rawFoodDescription))
            .retrieve()
            .body(PythonMealAnalysisResponse.class);

    LocalDate today = LocalDate.now();

    // 2. Find or create the DailyLog for today
    DailyLog dailyLog = dailyLogRepository.findByUser_IdAndLogDate(userId, today)
            .orElseGet(() -> {
                DailyLog newLog = new DailyLog();
                newLog.setLogDate(today);
                if (userId != null) {
                    newLog.setUser(userRepository.getReferenceById(userId));
                }
                return newLog;
            });

    // 3. Determine the slot name
    MealSlot slot = MealSlot.fromString(mealName);
    String resolvedMealName = (slot != null) ? slot.getDisplayName() : mealName;
    short slotNumber = (slot != null) ? (short) slot.getSlotNumber() : 0;

    // 4. Check if an entry for this meal slot/name already exists for today to update it
    MealEntry meal = dailyLog.getMealEntries().stream()
            .filter(m -> resolvedMealName.equalsIgnoreCase(m.getMealName()))
            .findFirst()
            .orElse(null);

    if (meal != null) {
    meal.setRawFoodDescription(rawFoodDescription);
    meal.setCalories(aiResponse.getTotalCalories());
    meal.setProtein(aiResponse.getTotalProtein());
    meal.setFibre(aiResponse.getTotalFibre());
    dailyLog.recalculateTotals();
} else {
    meal = new MealEntry();
    meal.setRawFoodDescription(rawFoodDescription);
    if (slot != null) {
        meal.setMealSlot(slotNumber);
    }
    meal.setMealName(resolvedMealName);
    meal.setCalories(aiResponse.getTotalCalories());
    meal.setProtein(aiResponse.getTotalProtein());
    meal.setFibre(aiResponse.getTotalFibre());
    dailyLog.addMealEntry(meal); // already calls recalculateTotals()
}

// 5. Save DailyLog (Cascades changes and persists updated totals)
DailyLog savedLog = dailyLogRepository.save(dailyLog);

MealEntry savedMeal = savedLog.getMealEntries().stream()
        .filter(m -> m.getMealName() != null && m.getMealName().equalsIgnoreCase(resolvedMealName))
        .reduce((first, second) -> second)
        .orElse(meal);

return new MealDetailResponse(savedMeal, aiResponse.getItems());

  
}

@Transactional(readOnly = true)
public Optional<DailyLog> getDailyLogForDate(UUID userId, LocalDate date) {
    return dailyLogRepository.findByUser_IdAndLogDate(userId, date);
}





}