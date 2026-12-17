package com.eduspark.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "exam_results")
public class Result implements Reportable {

   
    public static final double GRADE_A_PLUS = 80;
    public static final double GRADE_A = 70;
    public static final double GRADE_B = 60;
    public static final double GRADE_C = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Student student;

    @ManyToOne(optional = false)
    private Batch batch;

    private String examName;
    private double marks;
    private double totalMarks;
    private String feedback;
    private LocalDate examDate = LocalDate.now();

    public Result() { }

    public Result(Student student, Batch batch, String examName, double marks, double totalMarks, String feedback) {
        this.student = student;
        this.batch = batch;
        this.examName = examName;
        this.totalMarks = totalMarks;
        setMarks(marks);
        this.feedback = feedback;
    }

    public double getPercentage() {
        return totalMarks == 0 ? 0 : marks * 100.0 / totalMarks; 
    }

    public String getGrade() {
        double p = getPercentage();
        if (p >= GRADE_A_PLUS) return "A+";
        if (p >= GRADE_A) return "A";
        if (p >= GRADE_B) return "B";
        if (p >= GRADE_C) return "C";
        return "F";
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
    public String getExamName() { 
        return examName;
    }
    public double getMarks() {
        return marks;
    }

    /** [OOP: Encapsulation] marks can never be negative or above total. */
    public void setMarks(double marks) {
        if (marks < 0 || marks > totalMarks) throw new IllegalArgumentException("Marks must be between 0 and " + totalMarks);
        this.marks = marks;
    }

    public double getTotalMarks() {
        return totalMarks; 
    }
    public String getFeedback() {
        return feedback;
    }
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
    public LocalDate getExamDate() {
        return examDate;
    }

    @Override public String generateSummary() {
        return student.getName() + ": " + examName + " " + marks + "/" + totalMarks + " (" + getGrade() + ")"; 
    }
}
