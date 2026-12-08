package com.iiitb.academicerp.repository;

import com.iiitb.academicerp.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByCourseCodeIgnoreCase(String courseCode);

    List<Course> findAllByOrderByCourseIdDesc();

    @Query("SELECT DISTINCT cp.course FROM CoursePrerequisite cp WHERE cp.prerequisite.courseId = :courseId")
    List<Course> findCoursesRequiringAsPrerequisite(@Param("courseId") Long courseId);
}
