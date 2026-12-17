package com.eduspark.repository;

import com.eduspark.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStudentIdOrderByPaymentDateDescIdDesc(Long studentId);
    List<Payment> findTop20ByOrderByPaymentDateDescIdDesc();
    void deleteByStudentId(Long studentId);

    @Query("select sum(p.amount) from Payment p where p.student.id = :sid")
    BigDecimal sumByStudentId(@Param("sid") Long studentId);

    @Query("select sum(p.amount) from Payment p")
    BigDecimal sumAll();

    @Query("select sum(p.amount) from Payment p where p.paymentDate between :from and :to")
    BigDecimal sumBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
