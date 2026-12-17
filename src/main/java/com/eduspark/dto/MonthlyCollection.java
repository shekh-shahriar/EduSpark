package com.eduspark.dto;

import java.math.BigDecimal;

public record MonthlyCollection(String label, BigDecimal amount, int percent) { }
