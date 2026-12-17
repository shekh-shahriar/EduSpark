package com.eduspark.model;

public enum PaymentMethod {
    CASH("Cash"), BKASH("bKash"), NAGAD("Nagad"), CARD("Card");

    private final String label;

    PaymentMethod(String label) { this.label = label; }

    public String getLabel() { return label; }
}
