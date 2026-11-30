package com.example.balancedDietor.repository;

import com.example.balancedDietor.model.User;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;
import java.util.UUID;


public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email); // Spring generates the query automatically!
    Optional<User> findByAuthUserId(UUID authUserId);
    
}