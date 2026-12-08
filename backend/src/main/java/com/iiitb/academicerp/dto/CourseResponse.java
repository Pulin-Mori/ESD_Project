package com.iiitb.academicerp.dto;

import java.util.List;

public record CourseResponse(
        Long courseId,
        String courseCode,
        String name,
        String description,
        Integer year,
        String term,
        String faculty,
        Integer credits,
        Integer capacity,
        List<ScheduleDto> schedules,
        List<SpecialisationDto> specialisations,
        List<PrerequisiteDto> prerequisites
) {
    public record ScheduleDto(
            Long id,
            String day,
            String time,
            String room,
            String building
    ) {}

    public record SpecialisationDto(
            Long specialisationId,
            String code,
            String name,
            String description,
            Integer year,
            Integer creditsRequired
    ) {}

    public record PrerequisiteDto(
            Long id,
            Long prerequisiteCourseId,
            String prerequisiteCourseCode,
            String prerequisiteCourseName,
            String description
    ) {}
}
