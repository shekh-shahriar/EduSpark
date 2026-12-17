package com.eduspark.service;

import com.eduspark.exception.EduSparkException;
import com.eduspark.model.Batch;
import com.eduspark.model.Result;
import com.eduspark.model.Student;
import com.eduspark.repository.ResultRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ResultService extends BaseService<Result, Long> {
    private final ResultRepository resultRepository;
    private final StudentService studentService;
    private final BatchService batchService;

    public ResultService(ResultRepository resultRepository, StudentService studentService, BatchService batchService) {
        this.resultRepository = resultRepository;
        this.studentService = studentService;
        this.batchService = batchService;
    }

    @Override protected JpaRepository<Result, Long> repo() { return resultRepository; }
    @Override protected String entityName() { return "Result"; }

    @Transactional
    public Result record(Long studentId, Long batchId, String examName, double marks, double totalMarks, String feedback) {
        if (examName == null || examName.isBlank()) throw new EduSparkException("Exam name is required.");
        if (totalMarks <= 0) throw new EduSparkException("Total marks must be greater than zero.");
        Student s = studentService.findById(studentId);
        Batch b = batchService.findById(batchId);
        try {
            return save(new Result(s, b, examName, marks, totalMarks, feedback));
        } catch (IllegalArgumentException ex) {                       // thrown by Result.setMarks (encapsulation)
            throw new EduSparkException(s.getName() + ": " + ex.getMessage());
        }
    }

    public List<Result> findByStudent(Long studentId) { return resultRepository.findByStudentIdOrderByExamDateDescIdDesc(studentId); }
    public List<Result> findByBatch(Long batchId) { return resultRepository.findByBatchIdOrderByExamDateDescIdDesc(batchId); }

    public double averagePercent(Long studentId) {
        return findByStudent(studentId).stream().mapToDouble(Result::getPercentage).average().orElse(0);
    }
}
