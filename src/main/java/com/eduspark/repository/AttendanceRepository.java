package com.eduspark.repository;

import com.eduspark.model.Attendance;
import com.eduspark.model.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByBatchIdAndAttendanceDate(Long batchId, LocalDate date);
    long countByStudentId(Long studentId);
    long countByStudentIdAndStatus(Long studentId, AttendanceStatus status);
    long count();
    long countByStatus(AttendanceStatus status);
    void deleteByStudentId(Long studentId);
    void deleteByBatchId(Long batchId);
}
