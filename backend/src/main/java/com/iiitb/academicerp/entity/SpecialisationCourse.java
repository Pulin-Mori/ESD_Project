package com.iiitb.academicerp.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Specialisation_Course",
       uniqueConstraints = @UniqueConstraint(name = "uk_specialisation_course", columnNames = {"specialisation_id", "course_id"}))
public class SpecialisationCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "specialisation_id", nullable = false)
    private Specialisation specialisation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    public SpecialisationCourse() {
    }

    public SpecialisationCourse(Specialisation specialisation, Course course) {
        this.specialisation = specialisation;
        this.course = course;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Specialisation getSpecialisation() {
        return specialisation;
    }

    public void setSpecialisation(Specialisation specialisation) {
        this.specialisation = specialisation;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }
}
