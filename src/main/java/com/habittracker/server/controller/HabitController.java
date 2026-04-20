package com.habittracker.server.controller;

import com.habittracker.server.dto.habit.HabitRequest;
import com.habittracker.server.entity.Habit;
import com.habittracker.server.service.HabitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/habits")
@RequiredArgsConstructor
@Tag(name = "Habits", description = "Endpoints for managing habits and logging progress")
public class HabitController {

    private final HabitService habitService;

    @Operation(summary = "Create a new habit", description = "Creates a new habit for the authenticated user")
    @PostMapping
    public ResponseEntity<Habit> createHabit(
            @Valid @RequestBody HabitRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(habitService.createHabit(request, authentication.getName()));
    }

    @Operation(summary = "Get user habits", description = "Retrieves all habits for the authenticated user, optionally filtered by date")
    @GetMapping
    public ResponseEntity<List<Habit>> getHabits(
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate date,
            Authentication authentication
    ) {
        return ResponseEntity.ok(habitService.getUserHabits(authentication.getName(), date));
    }

    @Operation(summary = "Update a habit", description = "Updates an existing habit for the authenticated user")
    @PutMapping("/{habitId}")
    public ResponseEntity<Habit> updateHabit(
            @PathVariable java.util.UUID habitId,
            @Valid @RequestBody HabitRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(habitService.updateHabit(habitId, request, authentication.getName()));
    }

    @Operation(summary = "Delete a habit", description = "Deletes an existing habit for the authenticated user")
    @DeleteMapping("/{habitId}")
    public ResponseEntity<Void> deleteHabit(
            @PathVariable java.util.UUID habitId,
            Authentication authentication
    ) {
        habitService.deleteHabit(habitId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Log habit progress", description = "Logs progress for a specific habit on a given date")
    @PostMapping("/{habitId}/log")
    public ResponseEntity<Habit> logHabit(
            @PathVariable java.util.UUID habitId,
            @RequestParam(required = false) java.time.LocalDate date,
            @RequestParam(required = false) Double value,
            Authentication authentication
    ) {
        return ResponseEntity.ok(habitService.logHabit(habitId, authentication.getName(), date, value));
    }

    @Operation(summary = "Get habit logs", description = "Retrieves habit logs for the authenticated user within a date range")
    @GetMapping("/logs")
    public ResponseEntity<List<com.habittracker.server.dto.habit.HabitLogDto>> getHabitLogs(
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate endDate,
            Authentication authentication
    ) {
        return ResponseEntity.ok(habitService.getUserHabitLogs(authentication.getName(), startDate, endDate));
    }
}
