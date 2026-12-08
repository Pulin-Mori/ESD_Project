package com.iiitb.academicerp.service;

import com.iiitb.academicerp.dto.CourseRequest;
import com.iiitb.academicerp.dto.CourseRequest.PrerequisiteItem;
import com.iiitb.academicerp.dto.CourseRequest.ScheduleItem;
import com.iiitb.academicerp.dto.CourseResponse;
import com.iiitb.academicerp.dto.CourseResponse.SpecialisationDto;
import com.iiitb.academicerp.entity.*;
import com.iiitb.academicerp.exception.AppException;
import com.iiitb.academicerp.mapper.CourseMapper;
import com.iiitb.academicerp.repository.CourseRepository;
import com.iiitb.academicerp.repository.CourseScheduleRepository;
import com.iiitb.academicerp.repository.SpecialisationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private static final Pattern TIME_RANGE_24H_PATTERN =
            Pattern.compile("^(\\d{1,2}:\\d{2})\\s*-\\s*(\\d{1,2}:\\d{2})$");

    private final CourseRepository courseRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final SpecialisationRepository specialisationRepository;
    private final CourseMapper courseMapper;

    public CourseService(
            CourseRepository courseRepository,
            CourseScheduleRepository courseScheduleRepository,
            SpecialisationRepository specialisationRepository,
            CourseMapper courseMapper) {
        this.courseRepository = courseRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.specialisationRepository = specialisationRepository;
        this.courseMapper = courseMapper;
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        String normalizedCode = request.courseCode().trim().toUpperCase(Locale.ROOT);

        // 1. Validate unique course_code (409 Conflict)
        if (courseRepository.existsByCourseCodeIgnoreCase(normalizedCode)) {
            throw AppException.conflict("Course with code '" + normalizedCode + "' already exists.");
        }

        // 2. Validate Specialisation existence if provided (404 Not Found)
        Specialisation specialisation = null;
        if (request.specialisationId() != null) {
            specialisation = specialisationRepository.findById(request.specialisationId())
                    .orElseThrow(() -> AppException.notFound(
                            "Specialisation not found with ID: " + request.specialisationId()));
        }

        // 3. Validate Prerequisites existence & uniqueness (404 Not Found / 400 Bad Request)
        List<PrerequisiteItem> prereqRequests =
                request.prerequisites() != null ? request.prerequisites() : Collections.emptyList();
        Map<Long, Course> resolvedPrereqs = new LinkedHashMap<>();
        for (PrerequisiteItem item : prereqRequests) {
            Long prereqId = item.prerequisiteId();
            if (resolvedPrereqs.containsKey(prereqId)) {
                throw AppException.badRequest("Duplicate prerequisite course selected (ID: " + prereqId + ").");
            }
            Course prereqCourse = courseRepository.findById(prereqId)
                    .orElseThrow(() -> AppException.notFound("Prerequisite course not found with ID: " + prereqId));
            if (prereqCourse.getCourseCode().equalsIgnoreCase(normalizedCode)) {
                throw AppException.badRequest("A course cannot list itself as a prerequisite.");
            }
            resolvedPrereqs.put(prereqId, prereqCourse);
        }

        // 4. Validate Schedule slots & conflicts (400 Bad Request)
        String trimmedTerm = request.term().trim();
        String trimmedFaculty = request.faculty().trim();
        Set<String> seenScheduleSlots = new HashSet<>();

        for (ScheduleItem slot : request.schedules()) {
            String normalizedDay = normalizeDay(slot.day());
            String trimmedTime = slot.time().trim();
            String trimmedRoom = slot.room().trim();
            String trimmedBuilding = slot.building().trim();

            validateTimeRangeIfApplicable(trimmedTime);

            String slotKey = normalizedDay.toLowerCase(Locale.ROOT) + "|" + trimmedTime.toLowerCase(Locale.ROOT);
            if (!seenScheduleSlots.add(slotKey)) {
                throw AppException.badRequest(
                        "Duplicate schedule slot in request: " + normalizedDay + " (" + trimmedTime + ") appears more than once.");
            }

            List<CourseSchedule> roomConflicts = courseScheduleRepository.findConflictingRoomSchedules(
                    normalizedDay, trimmedTime, trimmedRoom, trimmedBuilding, request.year(), trimmedTerm);
            if (!roomConflicts.isEmpty()) {
                Course existing = roomConflicts.get(0).getCourse();
                throw AppException.badRequest("Schedule conflict: Room " + trimmedRoom + " (" + trimmedBuilding
                        + ") is already booked on " + normalizedDay + " at " + trimmedTime
                        + " for course " + existing.getCourseCode() + " (" + request.year() + " " + trimmedTerm + ").");
            }

            List<CourseSchedule> facultyConflicts = courseScheduleRepository.findConflictingFacultySchedules(
                    normalizedDay, trimmedTime, trimmedFaculty, request.year(), trimmedTerm);
            if (!facultyConflicts.isEmpty()) {
                Course existing = facultyConflicts.get(0).getCourse();
                throw AppException.badRequest("Schedule conflict: Faculty '" + trimmedFaculty
                        + "' is already scheduled on " + normalizedDay + " at " + trimmedTime
                        + " for course " + existing.getCourseCode() + " (" + request.year() + " " + trimmedTerm + ").");
            }
        }

        // 5. Persist Courses, Course_Schedule, Specialisation_Course, and Course_Prerequisite atomically via JPA cascade
        Course course = courseMapper.toEntity(request);
        for (ScheduleItem slot : request.schedules()) {
            course.getSchedules().add(courseMapper.toScheduleEntity(course, slot));
        }
        if (specialisation != null) {
            course.getSpecialisationCourses().add(new SpecialisationCourse(specialisation, course));
        }
        for (PrerequisiteItem item : prereqRequests) {
            String desc = (item.description() != null && !item.description().isBlank())
                    ? item.description().trim() : null;
            course.getPrerequisites().add(new CoursePrerequisite(course, resolvedPrereqs.get(item.prerequisiteId()), desc));
        }

        Course savedCourse = courseRepository.saveAndFlush(course);
        return courseMapper.toResponse(savedCourse);
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> AppException.notFound("Course not found with ID: " + courseId));

        List<Course> dependentCourses = courseRepository.findCoursesRequiringAsPrerequisite(courseId);
        if (!dependentCourses.isEmpty()) {
            String dependentCodes = dependentCourses.stream()
                    .map(Course::getCourseCode)
                    .collect(Collectors.joining(", "));
            throw AppException.conflict("Cannot delete course '" + course.getCourseCode()
                    + "' because it is required as a prerequisite by: " + dependentCodes + ".");
        }

        courseRepository.delete(course);
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAllByOrderByCourseIdDesc().stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> AppException.notFound("Course not found with ID: " + courseId));
        return courseMapper.toResponse(course);
    }

    @Transactional(readOnly = true)
    public List<SpecialisationDto> getAllSpecialisations() {
        return specialisationRepository.findAllByOrderByNameAsc().stream()
                .map(courseMapper::toSpecialisationDto)
                .toList();
    }

    private String normalizeDay(String rawDay) {
        String trimmed = rawDay.trim();
        return trimmed.substring(0, 1).toUpperCase(Locale.ROOT) + trimmed.substring(1).toLowerCase(Locale.ROOT);
    }

    private void validateTimeRangeIfApplicable(String timeSlot) {
        Matcher matcher = TIME_RANGE_24H_PATTERN.matcher(timeSlot);
        if (matcher.matches()) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H:mm");
            try {
                LocalTime start = LocalTime.parse(matcher.group(1), formatter);
                LocalTime end = LocalTime.parse(matcher.group(2), formatter);
                if (!end.isAfter(start)) {
                    throw AppException.badRequest(
                            "Invalid schedule time slot '" + timeSlot + "': end time must be strictly after start time.");
                }
            } catch (DateTimeParseException ex) {
                throw AppException.badRequest(
                        "Invalid schedule time format '" + timeSlot + "'. Expected valid 24-hour times (e.g., 09:30 - 11:00).");
            }
        }
    }
}
