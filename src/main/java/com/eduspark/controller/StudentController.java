package com.eduspark.controller;

import com.eduspark.model.Student;
import com.eduspark.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {
    private final StudentService studentService;
    private final ScheduleService scheduleService;
    private final PaymentService paymentService;
    private final ResultService resultService;
    private final ReportService reportService;
    private final NoticeService noticeService;

    public StudentController(StudentService studentService, ScheduleService scheduleService, PaymentService paymentService,
                             ResultService resultService, ReportService reportService, NoticeService noticeService) {
        this.studentService = studentService;
        this.scheduleService = scheduleService;
        this.paymentService = paymentService;
        this.resultService = resultService;
        this.reportService = reportService;
        this.noticeService = noticeService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model m) {
        Student s = studentService.findById((Long) session.getAttribute("userId"));
        BigDecimal fee = paymentService.getTotalFee(s);
        BigDecimal paid = paymentService.getPaid(s.getId());
        m.addAttribute("student", s);
        m.addAttribute("schedules", s.getBatch() == null ? List.of() : scheduleService.findForBatch(s.getBatch().getId()));
        m.addAttribute("fee", fee);
        m.addAttribute("paid", paid);
        m.addAttribute("due", fee.subtract(paid));
        m.addAttribute("payments", paymentService.historyOf(s.getId()));
        m.addAttribute("results", resultService.findByStudent(s.getId()));
        m.addAttribute("progress", reportService.progressOf(s));
        m.addAttribute("notices", noticeService.latest());
        return "student/dashboard";
    }
}
