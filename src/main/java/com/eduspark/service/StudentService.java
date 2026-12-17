package com.eduspark.service;

import com.eduspark.exception.BatchFullException;
import com.eduspark.exception.EduSparkException;
import com.eduspark.model.Batch;
import com.eduspark.model.Student;
import com.eduspark.repository.*;
import com.eduspark.util.IdGenerator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService extends BaseService<Student, Long> {
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final AttendanceRepository attendanceRepository;
    private final ResultRepository resultRepository;
    private final BatchService batchService;
    private final PasswordEncoder encoder;

    public StudentService(StudentRepository studentRepository, UserRepository userRepository,
                          PaymentRepository paymentRepository, AttendanceRepository attendanceRepository,
                          ResultRepository resultRepository, BatchService batchService, PasswordEncoder encoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
        this.attendanceRepository = attendanceRepository;
        this.resultRepository = resultRepository;
        this.batchService = batchService;
        this.encoder = encoder;
    }

    @Override protected JpaRepository<Student, Long> repo() { return studentRepository; }
    @Override protected String entityName() { return "Student"; }

    // [OOP: Method overloading] same name, different parameters
    @Transactional
    public Student register(Student s) {
        return register(s, null);
    }

    @Transactional
    public Student register(Student s, Long batchId) {
        AuthService.checkPassword(s.getPassword());
        if (userRepository.existsByEmail(s.getEmail()))
            throw new EduSparkException("Email already registered: " + s.getEmail());
        if (batchId != null) {
            assignBatch(s, batchService.findById(batchId));
        }
        if (s.getRollNo() == null || s.getRollNo().isBlank()) s.setRollNo(IdGenerator.roll(count() + 1));
        s.setPassword(encoder.encode(s.getPassword()));
        return save(s);
    }

    @Transactional
    public Student changeBatch(Long studentId, Long batchId) {
        Student s = findById(studentId);
        if (batchId == null) s.setBatch(null);
        else assignBatch(s, batchService.findById(batchId));
        return save(s);
    }

    private void assignBatch(Student s, Batch b) {
        boolean alreadyThere = s.getBatch() != null && s.getBatch().getId().equals(b.getId());
        if (!alreadyThere && b.isFull())
            throw new BatchFullException("Batch " + b.getName() + " is full (" + b.getCapacity() + " seats).");
        s.setBatch(b);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        paymentRepository.deleteByStudentId(id);
        attendanceRepository.deleteByStudentId(id);
        resultRepository.deleteByStudentId(id);
        super.delete(id);
    }
}
