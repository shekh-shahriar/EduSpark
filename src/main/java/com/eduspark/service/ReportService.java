package com.eduspark.service;

import com.eduspark.dto.BatchReportRow;
import com.eduspark.dto.StudentProgress;
import com.eduspark.model.Batch;
import com.eduspark.model.Student;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class ReportService {
    private final BatchService batchService;
    private final StudentService studentService;
    private final AttendanceService attendanceService;
    private final ResultService resultService;

    public ReportService(BatchService batchService, StudentService studentService,
                         AttendanceService attendanceService, ResultService resultService) {
        this.batchService = batchService;
        this.studentService = studentService;
        this.attendanceService = attendanceService;
        this.resultService = resultService;
    }

    @Transactional(readOnly = true)
    public List<BatchReportRow> batchReports() {
        return batchService.findAll().stream().map(b -> {
            List<Student> ss = b.getStudents();
            double att = ss.stream().mapToDouble(s -> attendanceService.attendancePercent(s.getId())).average().orElse(0);
            double score = ss.stream().mapToDouble(s -> resultService.averagePercent(s.getId())).average().orElse(0);
            return new BatchReportRow(b.getName(), b.getTutor() == null ? "-" : b.getTutor().getName(), ss.size(), att, score);
        }).collect(Collectors.toList());
    }

    public StudentProgress progressOf(Student s) {
        return new StudentProgress(s.getName(), s.getBatch() == null ? "-" : s.getBatch().getName(),
                attendanceService.classesHeld(s.getId()), attendanceService.classesPresent(s.getId()),
                attendanceService.attendancePercent(s.getId()), resultService.averagePercent(s.getId()));
    }

    public List<StudentProgress> allStudentProgress() {
        return studentService.findAll().stream().map(this::progressOf).collect(Collectors.toList());
    }
}
