package com.eduspark.repository;

import com.eduspark.model.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.DayOfWeek;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<ClassSchedule, Long> {
    List<ClassSchedule> findByDay(DayOfWeek day);
    List<ClassSchedule> findByBatchId(Long batchId);
    List<ClassSchedule> findByBatchTutorId(Long tutorId);
    void deleteByBatchId(Long batchId);
}
