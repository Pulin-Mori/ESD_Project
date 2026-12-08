package com.iiitb.academicerp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CourseRequest(
        @NotBlank(message = "Course code is required")
        @Size(min = 2, max = 50, message = "Course code must be between 2 and 50 characters")
        @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Course code may only contain letters, numbers, hyphens, and underscores")
        String courseCode,

        @NotBlank(message = "Course name is required")
        @Size(min = 3, max = 150, message = "Course name must be between 3 and 150 characters")
        String name,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @NotNull(message = "Year is required")
        @Min(value = 2000, message = "Year must be 2000 or later")
        @Max(value = 2100, message = "Year must not exceed 2100")
        Integer year,

        @NotBlank(message = "Term is required")
        @Size(max = 50, message = "Term must not exceed 50 characters")
        String term,

        @NotBlank(message = "Faculty name is required")
        @Size(min = 2, max = 150, message = "Faculty name must be between 2 and 150 characters")
        String faculty,

        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Credits must be a positive integer (at least 1)")
        @Max(value = 20, message = "Credits must not exceed 20")
        Integer credits,

        @NotNull(message = "Capacity is required")
        @Min(value = 1, message = "Capacity must be a positive integer (at least 1)")
        @Max(value = 2000, message = "Capacity must not exceed 2000")
        Integer capacity,

        @NotEmpty(message = "At least one schedule slot is required")
        @Valid
        List<@Valid ScheduleItem> schedules,

        Long specialisationId,

        @Valid
        List<@Valid PrerequisiteItem> prerequisites
) {
    public record ScheduleItem(
            @NotBlank(message = "Schedule day is required")
            @Pattern(regexp = "(?i)^(Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday)$",
                     message = "Day must be a valid day of the week (Monday through Sunday)")
            String day,

            @NotBlank(message = "Schedule time is required")
            @Size(min = 3, max = 50, message = "Schedule time must be between 3 and 50 characters")
            String time,

            @NotBlank(message = "Room is required")
            @Size(max = 50, message = "Room must not exceed 50 characters")
            String room,

            @NotBlank(message = "Building is required")
            @Size(max = 100, message = "Building must not exceed 100 characters")
            String building
    ) {}

    public record PrerequisiteItem(
            @NotNull(message = "Prerequisite course ID is required")
            Long prerequisiteId,

            @Size(max = 500, message = "Prerequisite description must not exceed 500 characters")
            String description
    ) {}
}
