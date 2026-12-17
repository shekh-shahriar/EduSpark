package com.eduspark.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "courses")
public class Course implements Reportable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fee = BigDecimal.ZERO;

    private int durationMonths;

    public Course() { }

    public Course(String title, String description, BigDecimal fee, int durationMonths) {
        this.title = title;
        this.description = description;
        setFee(fee);
        this.durationMonths = durationMonths;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getFee() { return fee; }

    public void setFee(BigDecimal fee) {
        if (fee == null || fee.signum() < 0) throw new IllegalArgumentException("Fee cannot be negative");
        this.fee = fee;
    }

    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }

    @Override public String generateSummary() { return title + " - fee " + fee + " for " + durationMonths + " months"; }
}
