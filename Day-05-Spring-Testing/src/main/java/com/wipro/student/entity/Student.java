package com.wipro.student.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;

    @NotBlank(message = "Student name cannot be empty")
    @Column(nullable = false)
    private String studentName;

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be a valid email address")
    @Column(unique = true)
    private String email;

    @DecimalMin(value = "0.0", message = "Marks must be at least 0")
    @DecimalMax(value = "100.0", message = "Marks must not be more than 100")
    private double marks;

    // One-to-One: a student has one address. CascadeType.ALL means saving/deleting the
    // student also saves/deletes the address. The FK column "address_id" is in students.
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "address_id")
    private Address address;

    // Many-to-One: many students belong to one department. FK column "department_id" in students.
    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    // Many-to-Many: students <-> courses through the join table "student_course".
    @ManyToMany
    @JoinTable(
            name = "student_course",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id"))
    private Set<Course> courses = new HashSet<>();

    public Student() {
    }

    public Student(String studentName, String email, double marks) {
        this.studentName = studentName;
        this.email = email;
        this.marks = marks;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public Set<Course> getCourses() { return courses; }
    public void setCourses(Set<Course> courses) { this.courses = courses; }
}
