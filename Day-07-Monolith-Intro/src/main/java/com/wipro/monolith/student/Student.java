package com.wipro.monolith.student;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;

    @Column(nullable = false)
    private String studentName;

    @Column(nullable = false, unique = true)
    private String email;

    // Only the id of the department is stored (no JPA relationship across modules).
    // This keeps the Student module easy to split into its own service later.
    @Column(nullable = false)
    private Long departmentId;

    public Student() {
    }

    public Student(String studentName, String email, Long departmentId) {
        this.studentName = studentName;
        this.email = email;
        this.departmentId = departmentId;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
}
