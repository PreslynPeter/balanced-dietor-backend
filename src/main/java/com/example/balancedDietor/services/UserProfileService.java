package com.example.balancedDietor.services;

import com.example.balancedDietor.dto.UserProfileRequest;
import com.example.balancedDietor.model.User;
import com.example.balancedDietor.model.UserProfile;
import com.example.balancedDietor.repository.UserProfileRepository;
import com.example.balancedDietor.repository.UserRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    public UserProfileService(UserRepository userRepository, UserProfileRepository userProfileRepository) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @Transactional(readOnly = true)
    public Optional<UserProfile> findByUserId(UUID userId) {
        return userProfileRepository.findById(userId);
    }

    @Transactional
    public UserProfile createUserProfileFromRequest(UserProfileRequest request, Jwt jwt) {
        UUID authUserId = UUID.fromString(jwt.getSubject());
        String email = jwt.getClaimAsString("email");

        // 1. Find or create the user from the verified token, not the request body
        User user = userRepository.findByAuthUserId(authUserId)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setAuthUserId(authUserId);
                    newUser.setEmail(email);
                    newUser.setAuthProvider("SUPABASE"); // see note below
                    return userRepository.save(newUser);
                });

        // 2. Load this user's profile, or create a new one
        UserProfile profile = userProfileRepository.findById(user.getId())
                .orElseGet(UserProfile::new);

        profile.setUser(user);
        profile.setDob(request.getDob());
        profile.setHeight(request.getHeight());
        profile.setWeight(request.getWeight());
        profile.setGender(request.getGender());

        // 3. Calculated targets
        BigDecimal targetCalories = calculateOptimumCalories(profile);
        profile.setTargetCalories(targetCalories);
        profile.setTargetProtein(calculateProteinTarget(profile, targetCalories));
        profile.setTargetFibre(calculateFibreTarget(profile));
        profile.setBmi(calculateBmi(profile));

        return userProfileRepository.save(profile);
    }

    private BigDecimal calculateOptimumCalories(UserProfile profile) {
        if (profile.getDob() == null || profile.getHeight() == null || profile.getWeight() == null) {
            return new BigDecimal("2000");
        }

        int age = Period.between(profile.getDob(), LocalDate.now()).getYears();
        double heightCm = profile.getHeight().doubleValue();
        double weightKg = profile.getWeight().doubleValue();

        double bmr;
        if ("MALE".equalsIgnoreCase(profile.getGender())) {
            bmr = (10 * weightKg) + (6.25 * heightCm) - (5 * age) + 5;
        } else {
            bmr = (10 * weightKg) + (6.25 * heightCm) - (5 * age) - 161;
        }

        double tdee = bmr * 1.55;
        return BigDecimal.valueOf(tdee).setScale(0, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateProteinTarget(UserProfile profile, BigDecimal targetCalories) {
        double weightKg = profile.getWeight() != null ? profile.getWeight().doubleValue() : 65.0;
        double proteinGrams = weightKg * 1.8;
        return BigDecimal.valueOf(proteinGrams).setScale(0, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateFibreTarget(UserProfile profile) {
        return new BigDecimal("25");
    }

    private BigDecimal calculateBmi(UserProfile profile) {
        if (profile.getHeight() == null || profile.getWeight() == null
                || profile.getHeight().compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        double heightMeters = profile.getHeight().doubleValue() / 100.0;
        double weightKg = profile.getWeight().doubleValue();
        double bmiValue = weightKg / (heightMeters * heightMeters);
        return BigDecimal.valueOf(bmiValue).setScale(2, RoundingMode.HALF_UP);
    }
}