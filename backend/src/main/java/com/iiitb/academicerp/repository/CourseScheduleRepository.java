package com.iiitb.academicerp.repository;

import com.iiitb.academicerp.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {

    @Query("""
            SELECT cs FROM CourseSchedule cs
            JOIN FETCH cs.course c
            WHERE LOWER(cs.day) = LOWER(:day)
              AND LOWER(cs.time) = LOWER(:time)
              AND LOWER(cs.room) = LOWER(:room)
              AND LOWER(cs.building) = LOWER(:building)
              AND c.year = :year
              AND LOWER(c.term) = LOWER(:term)
            """)
    List<CourseSchedule> findConflictingRoomSchedules(
            @Param("day") String day,
            @Param("time") String time,
            @Param("room") String room,
            @Param("building") String building,
            @Param("year") Integer year,
            @Param("term") String term
    );

    @Query("""
            SELECT cs FROM CourseSchedule cs
            JOIN FETCH cs.course c
            WHERE LOWER(cs.day) = LOWER(:day)
              AND LOWER(cs.time) = LOWER(:time)
              AND LOWER(c.faculty) = LOWER(:faculty)
              AND c.year = :year
              AND LOWER(c.term) = LOWER(:term)
            """)
    List<CourseSchedule> findConflictingFacultySchedules(
            @Param("day") String day,
            @Param("time") String time,
            @Param("faculty") String faculty,
            @Param("year") Integer year,
            @Param("term") String term
    );
}
