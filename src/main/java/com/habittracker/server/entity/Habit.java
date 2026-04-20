package com.habittracker.server.entity;

import com.habittracker.server.enums.Category;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "habits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE habits SET is_deleted = true WHERE id=? and version=?")
@SQLRestriction("is_deleted=false")
public class Habit extends BaseEntity {

    @Column(nullable = false)
    private String title;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Column(nullable = false)
    private String frequency; // e.g., "DAILY", "WEEKLY", "CUSTOM"

    @Column(name = "start_date", nullable = true)
    @Builder.Default
    private java.time.LocalDate startDate = java.time.LocalDate.now();

    @Column(name = "end_date")
    private java.time.LocalDate endDate;

    @Column(name = "current_streak", nullable = false)
    @Builder.Default
    private Integer currentStreak = 0;

    @Column(name = "longest_streak", nullable = false)
    @Builder.Default
    private Integer longestStreak = 0;

    @Column(name = "target_days_per_week")
    @Builder.Default
    private Integer targetDaysPerWeek = 7;

    @Column(name = "target_value")
    private Double targetValue;

    @Column(name = "target_unit")
    private String targetUnit;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Habit)) return false;
        return getId() != null && getId().equals(((Habit) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
