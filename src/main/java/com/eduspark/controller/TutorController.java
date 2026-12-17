package com.eduspark.controller;

import com.eduspark.exception.EduSparkException;
import com.eduspark.model.Batch;
import com.eduspark.model.Student;
import com.eduspark.model.Tutor;
import com.eduspark.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/tutor")
public class TutorController {
    private final TutorService tutorService;
    private final BatchService batchService;
    private final ScheduleService scheduleService;
    private final AttendanceService attendanceService;
    private final ResultService resultService;

    public TutorController(TutorService tutorService, BatchService batchService, ScheduleService scheduleService,
                           AttendanceService attendanceService, ResultService resultService) {
        this.tutorService = tutorService;
        this.batchService = batchService;
        this.scheduleService = scheduleService;
        this.attendanceService = attendanceService;
        this.resultService = resultService;
    }

    private Tutor currentTutor(HttpSession session) {
        return tutorService.findById((Long) session.getAttribute("userId"));
    }

    /** A tutor may only touch his/her own batches. */
    private Batch ownBatch(Tutor tutor, Long batchId) {
        List<Batch> mine = tutor.getBatches();
        if (batchId == null) return mine.isEmpty() ? null : mine.get(0);
        Batch b = batchService.findById(batchId);
        if (b.getTutor() == null || !b.getTutor().getId().equals(tutor.getId()))
            throw new EduSparkException("This batch is not assigned to you.");
        return b;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model m) {
        Tutor t = currentTutor(session);
        m.addAttribute("tutor", t);
        m.addAttribute("batches", t.getBatches());
        m.addAttribute("schedules", scheduleService.findForTutor(t.getId()));
        return "tutor/dashboard";
    }

    @GetMapping("/attendance")
    public String attendance(@RequestParam(required = false) Long batchId,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                             HttpSession session, Model m) {
        Tutor t = currentTutor(session);
        Batch selected = ownBatch(t, batchId);
        LocalDate d = date == null ? LocalDate.now() : date;
        m.addAttribute("batches", t.getBatches());
        m.addAttribute("selected", selected);
        m.addAttribute("date", d);
        if (selected != null) m.addAttribute("presentMap", attendanceService.presentMap(selected.getId(), d));
        return "tutor/attendance";
    }

    @PostMapping("/attendance")
    public String saveAttendance(@RequestParam Long batchId,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam(required = false) List<Long> present,
                                 HttpSession session, RedirectAttributes ra) {
        ownBatch(currentTutor(session), batchId);
        attendanceService.markBatch(batchId, date, present);
        ra.addFlashAttribute("msg", "Attendance saved for " + date);
        return "redirect:/tutor/attendance?batchId=" + batchId + "&date=" + date;
    }

    @GetMapping("/results")
    public String results(@RequestParam(required = false) Long batchId, HttpSession session, Model m) {
        Tutor t = currentTutor(session);
        Batch selected = ownBatch(t, batchId);
        m.addAttribute("batches", t.getBatches());
        m.addAttribute("selected", selected);
        if (selected != null) m.addAttribute("results", resultService.findByBatch(selected.getId()));
        return "tutor/results";
    }

    @PostMapping("/results")
    public String saveResults(@RequestParam Long batchId, @RequestParam String examName, @RequestParam double totalMarks,
                              @RequestParam Map<String, String> params, HttpSession session, RedirectAttributes ra) {
        Batch b = ownBatch(currentTutor(session), batchId);
        int saved = 0;
        for (Student s : b.getStudents()) {
            String marks = params.get("marks_" + s.getId());
            if (marks == null || marks.isBlank()) continue;           // blank = student did not sit the exam
            resultService.record(s.getId(), batchId, examName, Double.parseDouble(marks), totalMarks,
                    params.get("feedback_" + s.getId()));
            saved++;
        }
        ra.addFlashAttribute("msg", saved + " result(s) saved for " + examName);
        return "redirect:/tutor/results?batchId=" + batchId;
    }
}
