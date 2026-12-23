package com.wipro.marksservice.entity;

import jakarta.persistence.*;

/** A student the Marks Service has been told about through Kafka: their marks sheet is "opened". */
@Entity
@Table(name = "registered_students")
public class RegisteredStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false, unique = true)
    private Long studentId;

    private String studentName;
    private String departmentName;
    private String registeredAt;
    private String receivedAt;

    public RegisteredStudent() {
    }

    public RegisteredStudent(Long studentId, String studentName, String departmentName, String registeredAt, String receivedAt) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.departmentName = departmentName;
        this.registeredAt = registeredAt;
        this.receivedAt = receivedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(String registeredAt) { this.registeredAt = registeredAt; }

    public String getReceivedAt() { return receivedAt; }
    public void setReceivedAt(String receivedAt) { this.receivedAt = receivedAt; }
}
