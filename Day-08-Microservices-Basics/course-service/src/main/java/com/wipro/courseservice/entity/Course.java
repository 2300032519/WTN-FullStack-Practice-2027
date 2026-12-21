package com.wipro.courseservice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;

    @Column(nullable = false)
    private String courseName;

    private int credits;

    // Only the id of the department: the department itself lives in the Student Service
    @Column(nullable = false)
    private Long departmentId;

    public Course() {
    }

    public Course(String courseName, int credits, Long departmentId) {
        this.courseName = courseName;
        this.credits = credits;
        this.departmentId = departmentId;
    }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
}
