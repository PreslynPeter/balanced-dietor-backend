package com.example.balancedDietor.dto;

import java.time.LocalDate;
import java.util.List;

public record DailyLogDto(Long id, LocalDate logDate, List<MealEntryDto> mealEntries) {}