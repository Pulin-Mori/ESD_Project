package com.iiitb.academicerp.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Course_Schedule",
       uniqueConstraints = @UniqueConstraint(name = "uk_course_schedule_slot", columnNames = {"course_id", "day", "time"}))
public class CourseSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "time", nullable = false, length = 50)
    private String time;

    @Column(name = "day", nullable = false, length = 20)
    private String day;

    @Column(name = "room", nullable = false, length = 50)
    private String room;

    @Column(name = "building", nullable = false, length = 100)
    private String building;

    public CourseSchedule() {
    }

    public CourseSchedule(Course course, String day, String time, String room, String building) {
        this.course = course;
        this.day = day;
        this.time = time;
        this.room = room;
        this.building = building;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }
}
