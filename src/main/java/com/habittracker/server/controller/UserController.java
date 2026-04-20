package com.habittracker.server.controller;

import com.habittracker.server.dto.user.UserDto;
import com.habittracker.server.dto.user.UserGoalsDto;
import com.habittracker.server.entity.User;
import com.habittracker.server.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "User", description = "Endpoints for user profile and goals management")
public class UserController {

    private final UserRepository userRepository;

    @Operation(summary = "Get current user profile", description = "Retrieves information about the currently authenticated user, including level and XP")
    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        
        // Simple leveling math: next level = Math.ceil(currentLevel * 100 * 1.25^(level-1))
        int xpToNextLevel = (int) (100 * Math.pow(1.25, user.getLevel() - 1));

        return ResponseEntity.ok(UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .xp(user.getXp())
                .level(user.getLevel())
                .xpToNextLevel(xpToNextLevel)
                .dailyGoal(user.getDailyGoal())
                .weeklyGoal(user.getWeeklyGoal())
                .monthlyGoal(user.getMonthlyGoal())
                .build());
    }

    @Operation(summary = "Get user goals", description = "Retrieves the daily, weekly, and monthly goals for the authenticated user")
    @GetMapping("/goals")
    public ResponseEntity<UserGoalsDto> getGoals(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        UserGoalsDto dto = UserGoalsDto.builder()
                .dailyGoal(user.getDailyGoal())
                .weeklyGoal(user.getWeeklyGoal())
                .monthlyGoal(user.getMonthlyGoal())
                .build();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Update user goals", description = "Updates the daily, weekly, or monthly goals for the authenticated user")
    @PutMapping("/goals")
    public ResponseEntity<UserGoalsDto> updateGoals(
            @Valid @RequestBody UserGoalsDto request,
            Authentication authentication
    ) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        
        if (request.getDailyGoal() != null) user.setDailyGoal(request.getDailyGoal());
        if (request.getWeeklyGoal() != null) user.setWeeklyGoal(request.getWeeklyGoal());
        if (request.getMonthlyGoal() != null) user.setMonthlyGoal(request.getMonthlyGoal());
        
        userRepository.save(user);

        return ResponseEntity.ok(request);
    }
}
