package com.example.balancedDietor.controller;

import com.example.balancedDietor.dto.DailyLogDto;
import com.example.balancedDietor.dto.MealDetailResponse;
import com.example.balancedDietor.dto.MealEntryDto;
import com.example.balancedDietor.dto.MealRequest;

import com.example.balancedDietor.model.User;
import com.example.balancedDietor.services.CurrentUserService;
import com.example.balancedDietor.services.MealService;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/meals")
public class MealController {

    private final MealService mealService;
    private final CurrentUserService currentUserService;

    public MealController(MealService mealService, CurrentUserService currentUserService) {
        this.mealService = mealService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    public ResponseEntity<MealDetailResponse> logMeal(
            @RequestBody MealRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        User user = currentUserService.getCurrentUser(jwt);

        MealDetailResponse response = mealService.processAndSaveMeal(
                user.getId(),
                request.getRawFoodDescription(),
                request.getMealName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

@GetMapping("/daily-log")
public ResponseEntity<DailyLogDto> getDailyLog(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @AuthenticationPrincipal Jwt jwt) {

    User user = currentUserService.getCurrentUser(jwt);

    return mealService.getDailyLogForDate(user.getId(), date)
            .map(log -> new DailyLogDto(
                    log.getId(),
                    log.getLogDate(),
                    log.getMealEntries().stream()
                            .map(m -> new MealEntryDto(m.getId(), m.getMealName(), m.getMealSlot(),
                                    m.getRawFoodDescription(),
                                    m.getCalories(), m.getProtein(), m.getFibre()))
                            .toList()))
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().build());
}
}