package com.iiitb.academicerp.mapper;

import com.iiitb.academicerp.dto.CourseRequest;
import com.iiitb.academicerp.dto.CourseResponse;
import com.iiitb.academicerp.dto.CourseResponse.PrerequisiteDto;
import com.iiitb.academicerp.dto.CourseResponse.ScheduleDto;
import com.iiitb.academicerp.dto.CourseResponse.SpecialisationDto;
import com.iiitb.academicerp.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class CourseMapper {

    public Course toEntity(CourseRequest request) {
        Course course = new Course();
        course.setCourseCode(request.courseCode().trim().toUpperCase(Locale.ROOT));
        course.setName(request.name().trim());
        course.setDescription(request.description() != null ? request.description().trim() : null);
        course.setYear(request.year());
        course.setTerm(request.term().trim());
        course.setFaculty(request.faculty().trim());
        course.setCredits(request.credits());
        course.setCapacity(request.capacity());
        return course;
    }

    public CourseSchedule toScheduleEntity(Course course, CourseRequest.ScheduleItem slot) {
        String rawDay = slot.day().trim();
        String normalizedDay = rawDay.substring(0, 1).toUpperCase(Locale.ROOT)
                + rawDay.substring(1).toLowerCase(Locale.ROOT);
        return new CourseSchedule(course, normalizedDay, slot.time().trim(), slot.room().trim(), slot.building().trim());
    }

    public SpecialisationDto toSpecialisationDto(Specialisation s) {
        return new SpecialisationDto(
                s.getSpecialisationId(),
                s.getCode(),
                s.getName(),
                s.getDescription(),
                s.getYear(),
                s.getCreditsRequired()
        );
    }

    public CourseResponse toResponse(Course course) {
        List<ScheduleDto> schedules = course.getSchedules().stream()
                .map(s -> new ScheduleDto(s.getId(), s.getDay(), s.getTime(), s.getRoom(), s.getBuilding()))
                .toList();

        List<SpecialisationDto> specialisations = course.getSpecialisationCourses().stream()
                .map(SpecialisationCourse::getSpecialisation)
                .map(this::toSpecialisationDto)
                .toList();

        List<PrerequisiteDto> prerequisites = course.getPrerequisites().stream()
                .map(cp -> new PrerequisiteDto(
                        cp.getId(),
                        cp.getPrerequisite().getCourseId(),
                        cp.getPrerequisite().getCourseCode(),
                        cp.getPrerequisite().getName(),
                        cp.getDescription()
                ))
                .toList();

        return new CourseResponse(
                course.getCourseId(),
                course.getCourseCode(),
                course.getName(),
                course.getDescription(),
                course.getYear(),
                course.getTerm(),
                course.getFaculty(),
                course.getCredits(),
                course.getCapacity(),
                schedules,
                specialisations,
                prerequisites
        );
    }
}
