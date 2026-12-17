package com.eduspark.repository;

import com.eduspark.model.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByStudentIdOrderByExamDateDescIdDesc(Long studentId);
    List<Result> findByBatchIdOrderByExamDateDescIdDesc(Long batchId);
    void deleteByStudentId(Long studentId);
    void deleteByBatchId(Long batchId);
}
