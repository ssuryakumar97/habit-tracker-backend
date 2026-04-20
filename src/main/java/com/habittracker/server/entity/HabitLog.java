package com.habittracker.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import java.time.LocalDate;

@Entity
@Table(name = "habit_logs", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"habit_id", "log_date"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE habit_logs SET is_deleted = true WHERE id=? and version=?")
@SQLRestriction("is_deleted=false")
public class HabitLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "habit_id", nullable = false)
    private Habit habit;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(nullable = false)
    @Builder.Default
    private boolean completed = false;
    
    @Column(length = 500)
    private String notes;

    @Column(name = "recorded_value")
    private Double recordedValue;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HabitLog)) return false;
        return getId() != null && getId().equals(((HabitLog) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
