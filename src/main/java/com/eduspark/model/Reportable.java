package com.eduspark.model;

public interface Reportable {
    String generateSummary();

    default String reportTitle() {
        return getClass().getSimpleName() + " Report";
    }
}
