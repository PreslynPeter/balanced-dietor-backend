package com.example.balancedDietor.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum MealSlot {
    BREAKFAST(1, "Breakfast"),
    ELEVENSES(2, "Elevenses"),
    LUNCH(3, "Lunch"),
    SNACK(4, "Snack"),
    DINNER(5, "Dinner");
    

    private final int slotNumber;
    private final String displayName;

    MealSlot(int slotNumber, String displayName) {
        this.slotNumber = slotNumber;
        this.displayName = displayName;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    @JsonValue
    public String getDisplayName() {
        return displayName;
    }

    // Allows Jackson to deserialize case-insensitively from JSON strings like "lunch" or "Breakfast"
    @JsonCreator
    public static MealSlot fromString(String value) {
        if (value == null) return null;
        for (MealSlot slot : MealSlot.values()) {
            if (slot.displayName.equalsIgnoreCase(value) || slot.name().equalsIgnoreCase(value)) {
                return slot;
            }
        }
        throw new IllegalArgumentException("Invalid meal slot: " + value);
    }
}