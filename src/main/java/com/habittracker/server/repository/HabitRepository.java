package com.habittracker.server.repository;

import com.habittracker.server.entity.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HabitRepository extends JpaRepository<Habit, UUID> {
    List<Habit> findAllByUserId(UUID userId);

    @org.springframework.data.jpa.repository.Query("SELECT h FROM Habit h WHERE h.user.id = :userId AND " +
        "((h.startDate IS NULL OR h.startDate <= :date) AND (h.endDate IS NULL OR h.endDate >= :date) " +
        "OR EXISTS (SELECT 1 FROM HabitLog hl WHERE hl.habit = h AND hl.logDate = :date))")
    List<Habit> findAllByUserIdAndDateActive(
        @org.springframework.data.repository.query.Param("userId") UUID userId, 
        @org.springframework.data.repository.query.Param("date") java.time.LocalDate date
    );
}
