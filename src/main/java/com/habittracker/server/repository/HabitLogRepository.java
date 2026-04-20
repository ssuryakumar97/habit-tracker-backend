package com.habittracker.server.repository;

import com.habittracker.server.entity.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HabitLogRepository extends JpaRepository<HabitLog, UUID> {
    List<HabitLog> findAllByHabitId(UUID habitId);
    Optional<HabitLog> findByHabitIdAndLogDate(UUID habitId, LocalDate logDate);
    List<HabitLog> findAllByHabitIdAndLogDateBetween(UUID habitId, LocalDate startDate, LocalDate endDate);

    @org.springframework.data.jpa.repository.Query("SELECT hl FROM HabitLog hl WHERE hl.habit.user.id = :userId")
    List<HabitLog> findAllByUserId(@org.springframework.data.repository.query.Param("userId") UUID userId);

    @org.springframework.data.jpa.repository.Query("SELECT hl FROM HabitLog hl WHERE hl.habit.user.id = :userId AND hl.logDate BETWEEN :startDate AND :endDate")
    List<HabitLog> findAllByUserIdAndLogDateBetween(
            @org.springframework.data.repository.query.Param("userId") UUID userId, 
            java.time.LocalDate startDate, 
            java.time.LocalDate endDate
    );
}
