package com.example.balancedDietor.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor 
public class UserProfileRequest {

    // Fields matching your User entity for social login
    private String email;
    private String authProvider;
    private String providerId;

    // Fields for the UserProfile entity
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dob;
    private BigDecimal height;
    private String gender;
    private BigDecimal weight;
    private BigDecimal bmi;
  
}