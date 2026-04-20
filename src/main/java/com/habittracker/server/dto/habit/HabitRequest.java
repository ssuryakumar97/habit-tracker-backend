package com.habittracker.server.dto.habit;

import com.habittracker.server.enums.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HabitRequest {
    @NotBlank
    private String title;
    private String description;
    @NotNull
    private Category category;
    @NotBlank
    private String frequency;
    private Integer targetDaysPerWeek;
    private Double targetValue;
    private String targetUnit;
    private java.time.LocalDate startDate;
    private java.time.LocalDate endDate;
}
