package com.habittracker.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;

@Entity
@Table(name = "habit_goals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE habit_goals SET is_deleted = true WHERE id=? and version=?")
@SQLRestriction("is_deleted=false")
public class HabitGoal extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "habit_id", nullable = false)
    private Habit habit;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private Double targetValue;

    @Column(nullable = false)
    private String targetUnit; // e.g., "hrs", "km", "times"

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HabitGoal)) return false;
        return getId() != null && getId().equals(((HabitGoal) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
