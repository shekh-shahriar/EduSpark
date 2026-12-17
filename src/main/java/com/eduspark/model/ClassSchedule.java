package com.eduspark.model;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Table(name = "class_schedules")
public class ClassSchedule implements Reportable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Batch batch;

    @Enumerated(EnumType.STRING)
    @Column(name = "class_day", nullable = false)
    private DayOfWeek day;

    private LocalTime startTime;
    private LocalTime endTime;
    private String room;

    public ClassSchedule() { }

    public ClassSchedule(Batch batch, DayOfWeek day, LocalTime startTime, LocalTime endTime, String room) {
        this.batch = batch;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
    }

    /** Two classes clash when they are on the same day and their times overlap. */
    public boolean overlaps(ClassSchedule other) {
        return day == other.day && startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    public Tutor getTutor() { return batch == null ? null : batch.getTutor(); }

    public Long getId() { return id; }
    public Batch getBatch() { return batch; }
    public void setBatch(Batch batch) { this.batch = batch; }
    public DayOfWeek getDay() { return day; }
    public void setDay(DayOfWeek day) { this.day = day; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    @Override public String generateSummary() { return batch.getName() + " on " + day + " " + startTime + "-" + endTime + " @ " + room; }
}
