package com.eduspark.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tutors")
public class Tutor extends User {

    private String subject;
    private String qualification;

    @OneToMany(mappedBy = "tutor")
    private List<Batch> batches = new ArrayList<>();

    public Tutor() { }

    public Tutor(String name, String email, String password, String phone, String subject, String qualification) {
        super(name, email, password, phone);
        this.subject = subject;
        this.qualification = qualification;
    }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public List<Batch> getBatches() { return batches; }

    @Override public Role getRole() { return Role.TUTOR; }
    @Override public String getDashboardPath() { return "/tutor/dashboard"; }
    @Override public String generateSummary() { return "Tutor " + getName() + " teaches " + subject; }
}
