package com.eduspark.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payments")
public class Payment implements Reportable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Student student;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    private LocalDate paymentDate = LocalDate.now();

    @Enumerated(EnumType.STRING)
    private PaymentMethod method = PaymentMethod.CASH;

    private String receiptNo;
    private String note;

    public Payment() { }

    public Payment(Student student, BigDecimal amount, PaymentMethod method, String note) {
        this.student = student;
        this.amount = amount;
        this.method = method;
        this.note = note;
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public PaymentMethod getMethod() { return method; }
    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
    public String getNote() { return note; }

    @Override public String generateSummary() { return receiptNo + ": " + student.getName() + " paid " + amount + " via " + method.getLabel(); }
}
