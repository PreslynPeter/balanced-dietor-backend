package com.example.balancedDietor.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Getter
@Setter
@Table(name = "user_profiles", schema = "public")
@EntityListeners(AuditingEntityListener.class)
public class UserProfile {

    @Id
    @Column(name = "user_id")
    private UUID id; // Satisfies the @Id requirement using the primary key column name

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "height", precision = 5, scale = 2)
    private BigDecimal height;

    @Column(name = "weight", precision = 5, scale = 2)
    private BigDecimal weight;

    @Column(name = "bmi", precision = 4, scale = 2)
    private BigDecimal bmi;

    @Column(name = "target_calories")
    private BigDecimal targetCalories ;

    @Column(name = "target_protein")
    private BigDecimal targetProtein = new BigDecimal("150.00");

    @Column(name = "target_fibre")
    private BigDecimal targetFibre = new BigDecimal("30.00");

    @LastModifiedDate
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "gender")
    private String gender;

    public UserProfile() {}
}