package com.eduspark.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "batches")
public class Batch implements Reportable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne
    private Course course;

    @ManyToOne
    private Tutor tutor;

    private int capacity;

    @OneToMany(mappedBy = "batch")
    private List<Student> students = new ArrayList<>();

    public Batch() { }

    public Batch(String name, Course course, Tutor tutor, int capacity) {
        this.name = name;
        this.course = course;
        this.tutor = tutor;
        this.capacity = capacity;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public Tutor getTutor() { return tutor; }
    public void setTutor(Tutor tutor) { this.tutor = tutor; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public List<Student> getStudents() { return students; }

    public int getEnrolled() { return students.size(); }
    public boolean isFull() { return getEnrolled() >= capacity; }
    public String getLabel() { return name + (course == null ? "" : " - " + course.getTitle()); }

    @Override public String generateSummary() { return "Batch " + name + " (capacity " + capacity + ")"; }
    @Override public String toString() { return name; }
}
