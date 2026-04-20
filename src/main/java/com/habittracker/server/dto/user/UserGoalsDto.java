package com.habittracker.server.dto.user;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserGoalsDto {
    @Min(0)
    private Integer dailyGoal;
    
    @Min(0)
    private Integer weeklyGoal;
    
    @Min(0)
    private Integer monthlyGoal;
}
