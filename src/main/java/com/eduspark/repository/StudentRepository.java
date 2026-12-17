package com.eduspark.repository;

import com.eduspark.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByBatchId(Long batchId);
}
