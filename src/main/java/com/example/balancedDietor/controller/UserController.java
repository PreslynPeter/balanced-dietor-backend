package com.example.balancedDietor.controller;

import com.example.balancedDietor.dto.UserProfileRequest;
import com.example.balancedDietor.model.User;
import com.example.balancedDietor.model.UserProfile;
import com.example.balancedDietor.services.CurrentUserService;
import com.example.balancedDietor.services.UserProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserProfileService userProfileService;
    private final CurrentUserService currentUserService;

    public UserController(UserProfileService userProfileService,
                          CurrentUserService currentUserService) {
        this.userProfileService = userProfileService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("User API is up and running!");
    }

    @PostMapping("/profile")
    public ResponseEntity<UserProfile> createProfile(
            @RequestBody UserProfileRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UserProfile savedProfile = userProfileService.createUserProfileFromRequest(request, jwt);
        return ResponseEntity.ok(savedProfile);
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfile> getMe(@AuthenticationPrincipal Jwt jwt) {
        User user = currentUserService.getCurrentUser(jwt);
        return userProfileService.findByUserId(user.getId())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}