package com.habittracker.server.repository;

import com.habittracker.server.entity.HabitGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HabitGoalRepository extends JpaRepository<HabitGoal, UUID> {
    List<HabitGoal> findAllByHabitIdOrderByStartDateDesc(UUID habitId);
}
