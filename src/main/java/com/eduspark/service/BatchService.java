package com.eduspark.service;

import com.eduspark.exception.EduSparkException;
import com.eduspark.model.Batch;
import com.eduspark.model.Student;
import com.eduspark.repository.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class BatchService extends BaseService<Batch, Long> {
    private final BatchRepository batchRepository;
    private final StudentRepository studentRepository;
    private final ScheduleRepository scheduleRepository;
    private final AttendanceRepository attendanceRepository;
    private final ResultRepository resultRepository;
    private final CourseService courseService;
    private final TutorService tutorService;

    public BatchService(BatchRepository batchRepository, StudentRepository studentRepository,
                        ScheduleRepository scheduleRepository, AttendanceRepository attendanceRepository,
                        ResultRepository resultRepository, CourseService courseService, TutorService tutorService) {
        this.batchRepository = batchRepository;
        this.studentRepository = studentRepository;
        this.scheduleRepository = scheduleRepository;
        this.attendanceRepository = attendanceRepository;
        this.resultRepository = resultRepository;
        this.courseService = courseService;
        this.tutorService = tutorService;
    }

    @Override protected JpaRepository<Batch, Long> repo() { return batchRepository; }
    @Override protected String entityName() { return "Batch"; }

    @Override
    protected void validate(Batch b) {
        if (b.getName() == null || b.getName().isBlank()) throw new EduSparkException("Batch name is required");
        if (b.getCapacity() <= 0) throw new EduSparkException("Capacity must be greater than zero");
    }

    @Transactional
    public Batch create(String name, Long courseId, Long tutorId, int capacity) {
        Batch b = new Batch(name, courseService.findById(courseId),
                tutorId == null ? null : tutorService.findById(tutorId), capacity);
        return save(b);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Batch b = findById(id);
        List<Student> students = new ArrayList<>(b.getStudents());
        for (Student s : students) {
            s.setBatch(null);
            studentRepository.save(s);
        }
        scheduleRepository.deleteByBatchId(id);
        attendanceRepository.deleteByBatchId(id);
        resultRepository.deleteByBatchId(id);
        super.delete(id);
    }
}
