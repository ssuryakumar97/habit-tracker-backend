package com.habittracker.server.entity;

import com.habittracker.server.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE users SET is_deleted = true WHERE id=? and version=?")
@SQLRestriction("is_deleted=false")
public class User extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    @Builder.Default
    private Integer xp = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer level = 1;

    @Column(name = "daily_goal")
    @Builder.Default
    private Integer dailyGoal = 3;

    @Column(name = "weekly_goal")
    @Builder.Default
    private Integer weeklyGoal = 20;

    @Column(name = "monthly_goal")
    @Builder.Default
    private Integer monthlyGoal = 80;

    public Integer getDailyGoal() {
        return dailyGoal != null ? dailyGoal : 3;
    }

    public Integer getWeeklyGoal() {
        return weeklyGoal != null ? weeklyGoal : 20;
    }

    public Integer getMonthlyGoal() {
        return monthlyGoal != null ? monthlyGoal : 80;
    }

    // Use only ID for equals and hashcode to prevent lazy loading issues
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        return getId() != null && getId().equals(((User) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
