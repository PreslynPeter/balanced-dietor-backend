package com.example.balancedDietor.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;


import com.example.balancedDietor.model.DailyLog;


public interface DailyLogRepository extends JpaRepository<DailyLog, Long>{
    Optional<DailyLog> findByUser_IdAndLogDate(UUID userId, LocalDate logDate);
}


