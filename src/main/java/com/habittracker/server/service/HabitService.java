package com.habittracker.server.service;

import com.habittracker.server.dto.habit.HabitRequest;
import com.habittracker.server.entity.Habit;
import com.habittracker.server.entity.User;
import com.habittracker.server.repository.HabitRepository;
import com.habittracker.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HabitService {

    private final HabitRepository habitRepository;
    private final UserRepository userRepository;
    private final com.habittracker.server.repository.HabitLogRepository habitLogRepository;
    private final com.habittracker.server.repository.HabitGoalRepository habitGoalRepository;

    public Habit createHabit(HabitRequest request, String username) {
        User user = userRepository.findByUsername(username).orElseThrow();

        Habit habit = Habit.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .frequency(request.getFrequency())
                .startDate(request.getStartDate() != null ? request.getStartDate() : java.time.LocalDate.now())
                .endDate(request.getEndDate())
                .targetDaysPerWeek(request.getTargetDaysPerWeek() != null ? request.getTargetDaysPerWeek() : 7)
                .targetValue(request.getTargetValue())
                .targetUnit(request.getTargetUnit())
                .user(user)
                .build();
        
        habit = habitRepository.save(habit);

        if (request.getTargetValue() != null) {
            com.habittracker.server.entity.HabitGoal goal = com.habittracker.server.entity.HabitGoal.builder()
                    .habit(habit)
                    .startDate(java.time.LocalDate.now())
                    // Example logic: yearly by default unless stated otherwise, or just generic far future
                    .endDate(java.time.LocalDate.now().plusYears(1))
                    .targetValue(request.getTargetValue())
                    .targetUnit(request.getTargetUnit() != null ? request.getTargetUnit() : "")
                    .build();
            habitGoalRepository.save(goal);
        }

        return habit;
    }

    @Transactional
    public Habit updateHabit(UUID habitId, HabitRequest request, String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        Habit habit = habitRepository.findById(habitId).orElseThrow();
        
        if (!habit.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to habit");
        }

        habit.setTitle(request.getTitle());
        habit.setDescription(request.getDescription());
        habit.setCategory(request.getCategory());
        habit.setFrequency(request.getFrequency());
        habit.setStartDate(request.getStartDate() != null ? request.getStartDate() : habit.getStartDate());
        habit.setEndDate(request.getEndDate());
        if (request.getTargetDaysPerWeek() != null) habit.setTargetDaysPerWeek(request.getTargetDaysPerWeek());
        
        if (request.getTargetValue() != null && !request.getTargetValue().equals(habit.getTargetValue())) {
            habit.setTargetValue(request.getTargetValue());
            habit.setTargetUnit(request.getTargetUnit());
            
            // Add new goal period
            com.habittracker.server.entity.HabitGoal goal = com.habittracker.server.entity.HabitGoal.builder()
                    .habit(habit)
                    .startDate(java.time.LocalDate.now())
                    .endDate(java.time.LocalDate.now().plusYears(1))
                    .targetValue(request.getTargetValue())
                    .targetUnit(request.getTargetUnit() != null ? request.getTargetUnit() : "")
                    .build();
            habitGoalRepository.save(goal);
        }
        
        return habitRepository.save(habit);
    }

    @Transactional
    public void deleteHabit(UUID habitId, String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        Habit habit = habitRepository.findById(habitId).orElseThrow();
        if (!habit.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        habitRepository.delete(habit);
    }

    public List<Habit> getUserHabits(String username, java.time.LocalDate date) {
        User user = userRepository.findByUsername(username).orElseThrow();
        if (date != null) {
            return habitRepository.findAllByUserIdAndDateActive(user.getId(), date);
        }
        return habitRepository.findAllByUserId(user.getId());
    }

    @Transactional
    public Habit logHabit(UUID habitId, String username, java.time.LocalDate logDate, Double value) {
        User user = userRepository.findByUsername(username).orElseThrow();
        Habit habit = habitRepository.findById(habitId).orElseThrow();
        
        if (!habit.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to habit");
        }

        java.time.LocalDate targetDate = logDate != null ? logDate : java.time.LocalDate.now();
        java.util.Optional<com.habittracker.server.entity.HabitLog> existingLog = habitLogRepository.findByHabitIdAndLogDate(habitId, targetDate);
        
        if (existingLog.isPresent()) {
            com.habittracker.server.entity.HabitLog log = existingLog.get();
            boolean previouslyCompleted = log.isCompleted();
            
            if (value != null) {
                log.setRecordedValue(value);
                log.setCompleted(true);
            } else {
                log.setCompleted(!log.isCompleted());
            }
            
            // XP Logic for toggle
            if (previouslyCompleted && !log.isCompleted()) {
                // Undo: Subtract XP
                addXpToUser(user, -10);
                habit.setCurrentStreak(Math.max(0, habit.getCurrentStreak() - 1));
            } else if (!previouslyCompleted && log.isCompleted()) {
                // Redo: Add XP
                addXpToUser(user, 10);
                habit.setCurrentStreak(habit.getCurrentStreak() + 1);
            }
            
            habitLogRepository.save(log);
            return habitRepository.save(habit);
        }

        // New Log
        com.habittracker.server.entity.HabitLog log = com.habittracker.server.entity.HabitLog.builder()
                .habit(habit)
                .logDate(targetDate)
                .completed(true)
                .recordedValue(value)
                .build();
        habitLogRepository.save(log);

        habit.setCurrentStreak(habit.getCurrentStreak() + 1);
        if (habit.getCurrentStreak() > habit.getLongestStreak()) {
            habit.setLongestStreak(habit.getCurrentStreak());
        }

        // Advanced XP Calculation
        int xpGained = 10;
        // Streak Bonuses
        if (habit.getCurrentStreak() == 7) xpGained += 20;
        if (habit.getCurrentStreak() == 30) xpGained += 100;
        
        addXpToUser(user, xpGained);
        
        return habitRepository.save(habit);
    }

    public List<com.habittracker.server.dto.habit.HabitLogDto> getUserHabitLogs(
            String username, 
            java.time.LocalDate startDate, 
            java.time.LocalDate endDate
    ) {
        User user = userRepository.findByUsername(username).orElseThrow();
        
        java.util.List<com.habittracker.server.entity.HabitLog> logs;
        if (startDate != null && endDate != null) {
            logs = habitLogRepository.findAllByUserIdAndLogDateBetween(user.getId(), startDate, endDate);
        } else {
            logs = habitLogRepository.findAllByUserId(user.getId());
        }

        return logs.stream().map(log -> 
            com.habittracker.server.dto.habit.HabitLogDto.builder()
                .id(log.getId())
                .habitId(log.getHabit().getId())
                .habitTitle(log.getHabit().getTitle())
                .logDate(log.getLogDate())
                .completed(log.isCompleted())
                .recordedValue(log.getRecordedValue())
                .build()
        ).collect(java.util.stream.Collectors.toList());
    }

    // Gamification Logic example:
    public void addXpToUser(User user, int xpGained) {
        user.setXp(Math.max(0, user.getXp() + xpGained));
        
        // Dynamic leveling algorithm: next level = floor(100 * 1.25^(level-1))
        // If gaining XP, check if level up
        if (xpGained > 0) {
            while (user.getXp() >= (int) (100 * Math.pow(1.25, user.getLevel() - 1))) {
                user.setLevel(user.getLevel() + 1);
            }
        } 
        // If losing XP, check if level down
        else if (xpGained < 0 && user.getLevel() > 1) {
            while (user.getXp() < (int) (100 * Math.pow(1.25, user.getLevel() - 2))) {
                user.setLevel(user.getLevel() - 1);
                if (user.getLevel() == 1) break;
            }
        }
        
        userRepository.save(user);
    }
}
