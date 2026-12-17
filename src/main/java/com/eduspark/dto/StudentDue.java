package com.eduspark.dto;

import com.eduspark.model.Student;
import java.math.BigDecimal;

public record StudentDue(Student student, BigDecimal totalFee, BigDecimal paid, BigDecimal due) { }
