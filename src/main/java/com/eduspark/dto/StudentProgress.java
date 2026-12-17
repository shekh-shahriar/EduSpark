package com.eduspark.dto;

public record StudentProgress(String studentName, String batchName, long classesHeld, long classesPresent,
                              double attendancePercent, double avgScorePercent) { }
