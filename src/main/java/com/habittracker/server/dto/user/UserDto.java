package com.habittracker.server.dto.user;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class UserDto {
    private UUID id;
    private String username;
    private String email;
    private Integer xp;
    private Integer level;
    private Integer xpToNextLevel;
    private Integer dailyGoal;
    private Integer weeklyGoal;
    private Integer monthlyGoal;
}
