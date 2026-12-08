package com.iiitb.academicerp.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Course_Prerequisite",
       uniqueConstraints = @UniqueConstraint(name = "uk_course_prerequisite", columnNames = {"course_id", "prerequisite"}))
public class CoursePrerequisite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "prerequisite", nullable = false)
    private Course prerequisite;

    @Column(name = "description", length = 500)
    private String description;

    public CoursePrerequisite() {
    }

    public CoursePrerequisite(Course course, Course prerequisite, String description) {
        this.course = course;
        this.prerequisite = prerequisite;
        this.description = description;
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

    public Course getPrerequisite() {
        return prerequisite;
    }

    public void setPrerequisite(Course prerequisite) {
        this.prerequisite = prerequisite;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
