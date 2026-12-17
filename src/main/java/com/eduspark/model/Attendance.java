package com.eduspark.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "attendance_records")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Student student;

    @ManyToOne(optional = false)
    private Batch batch;

    private LocalDate attendanceDate;

    @Enumerated(EnumType.STRING)
    private AttendanceStatus status;

    public Attendance() {
        
    }

    public Attendance(Student student, Batch batch, LocalDate attendanceDate, AttendanceStatus status) {
        this.student = student;
        this.batch = batch;
        this.attendanceDate = attendanceDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }
    public Student getStudent() { 
        return student; 
    }
    public Batch getBatch() { 
        return batch;
    }
    public LocalDate getAttendanceDate() { 
        return attendanceDate;
    }
    public AttendanceStatus getStatus() {
        return status;
    }
    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}
