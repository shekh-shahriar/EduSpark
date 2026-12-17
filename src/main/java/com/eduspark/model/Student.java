package com.eduspark.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "students")
public class Student extends User {

    private String rollNo;
    private String guardianName;
    private String guardianPhone;
    private String address;
    private LocalDate admissionDate = LocalDate.now();

    @ManyToOne
    @JoinColumn(name = "batch_id")
    private Batch batch;

    public Student() { }

    public Student(String name, String email, String password) {
        this(name, email, password, null, null, null, null);
    }

    public Student(String name, String email, String password, String phone,
                   String guardianName, String guardianPhone, String address) {
        super(name, email, password, phone);
        this.guardianName = guardianName;
        this.guardianPhone = guardianPhone;
        this.address = address;
    }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    public String getGuardianName() { return guardianName; }
    public void setGuardianName(String guardianName) { this.guardianName = guardianName; }
    public String getGuardianPhone() { return guardianPhone; }
    public void setGuardianPhone(String guardianPhone) { this.guardianPhone = guardianPhone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public LocalDate getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(LocalDate admissionDate) { this.admissionDate = admissionDate; }
    public Batch getBatch() { return batch; }
    public void setBatch(Batch batch) { this.batch = batch; }

    @Override public Role getRole() { return Role.STUDENT; }
    @Override public String getDashboardPath() { return "/student/dashboard"; }
    @Override public String generateSummary() {
        return "Student " + getName() + " [" + rollNo + "] in " + (batch == null ? "no batch" : batch.getName());
    }
}
