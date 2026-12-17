package com.eduspark.service;

import com.eduspark.model.*;
import com.eduspark.notify.NotificationService;
import com.eduspark.repository.AttendanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final BatchService batchService;
    private final NotificationService notificationService;

    public AttendanceService(AttendanceRepository attendanceRepository, BatchService batchService,
                             NotificationService notificationService) {
        this.attendanceRepository = attendanceRepository;
        this.batchService = batchService;
        this.notificationService = notificationService;
    }

    /** Tutor marks attendance: students in presentIds are PRESENT, everybody else in the batch is ABSENT. */
    @Transactional
    public void markBatch(Long batchId, LocalDate date, Collection<Long> presentIds) {
        Batch batch = batchService.findById(batchId);
        Set<Long> present = presentIds == null ? Set.of() : new HashSet<>(presentIds);
        Map<Long, Attendance> existing = attendanceRepository.findByBatchIdAndAttendanceDate(batchId, date).stream()
                .collect(Collectors.toMap(a -> a.getStudent().getId(), a -> a));

        for (Student s : batch.getStudents()) {
            Attendance a = existing.getOrDefault(s.getId(), new Attendance(s, batch, date, AttendanceStatus.ABSENT));
            AttendanceStatus status = present.contains(s.getId()) ? AttendanceStatus.PRESENT : AttendanceStatus.ABSENT;
            boolean becameAbsent = status == AttendanceStatus.ABSENT && a.getStatus() != AttendanceStatus.ABSENT;
            a.setStatus(status);
            attendanceRepository.save(a);
            if (status == AttendanceStatus.ABSENT && (becameAbsent || !existing.containsKey(s.getId()))) {
                notificationService.notifyStudent(s, s.getName() + " was absent on " + date + " (" + batch.getName() + ").");
            }
        }
    }

    public Map<Long, Boolean> presentMap(Long batchId, LocalDate date) {
        Map<Long, Boolean> map = new HashMap<>();
        for (Attendance a : attendanceRepository.findByBatchIdAndAttendanceDate(batchId, date)) {
            map.put(a.getStudent().getId(), a.getStatus() == AttendanceStatus.PRESENT);
        }
        return map;
    }

    public long classesHeld(Long studentId) { return attendanceRepository.countByStudentId(studentId); }

    public long classesPresent(Long studentId) {
        return attendanceRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.PRESENT);
    }

    public double attendancePercent(Long studentId) {
        long total = classesHeld(studentId);
        return total == 0 ? 0 : classesPresent(studentId) * 100.0 / total;
    }

    public double overallPercent() {
        long total = attendanceRepository.count();
        return total == 0 ? 0 : attendanceRepository.countByStatus(AttendanceStatus.PRESENT) * 100.0 / total;
    }
}
