package com.example.balancedDietor.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "daily_logs", schema = "public", uniqueConstraints = {
    @UniqueConstraint(name = "unique_user_date", columnNames = {"user_id", "log_date"})
})
public class DailyLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Matches bigserial
    private Long id;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;
    
    // Maps to the 'user_id' foreign key column, matching the database's nullable constraint[cite: 4]
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true) 
    private User user;

    @Column(name = "total_calories")
    private Integer totalCalories = 0;

    @Column(name = "total_protein")
    private BigDecimal totalProtein = BigDecimal.ZERO;

    @Column(name = "total_fibre")
    private BigDecimal totalFibre = BigDecimal.ZERO;

    @Column(name = "evaluation_summary", columnDefinition = "TEXT")
    private String evaluationSummary;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "dailyLog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MealEntry> mealEntries = new ArrayList<>();

    public DailyLog() {}

    // Helper method to keep bi-directional relationship in sync
    // Helper method to keep bi-directional relationship AND totals in sync
    public void addMealEntry(MealEntry meal) {
        mealEntries.add(meal);
        meal.setDailyLog(this);
        recalculateTotals(); // <-- Add this line so totals update automatically!
    }

    // Automatically sums up calories, protein, and fibre from all linked meal entries
    public void recalculateTotals() {
        this.totalCalories = mealEntries.stream()
                .mapToInt(m -> m.getCalories() != null ? m.getCalories().intValue() : 0)
                .sum();

        this.totalProtein = mealEntries.stream()
                .map(m -> m.getProtein() != null ? BigDecimal.valueOf(m.getProtein()) : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalFibre = mealEntries.stream()
                .map(m -> m.getFibre() != null ? BigDecimal.valueOf(m.getFibre()) : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}