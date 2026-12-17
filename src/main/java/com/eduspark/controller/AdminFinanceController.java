package com.eduspark.controller;

import com.eduspark.model.PaymentMethod;
import com.eduspark.service.PaymentService;
import com.eduspark.service.ReportService;
import com.eduspark.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
public class AdminFinanceController {
    private final PaymentService paymentService;
    private final StudentService studentService;
    private final ReportService reportService;

    public AdminFinanceController(PaymentService paymentService, StudentService studentService, ReportService reportService) {
        this.paymentService = paymentService;
        this.studentService = studentService;
        this.reportService = reportService;
    }

    @GetMapping("/payments")
    public String payments(Model m) {
        m.addAttribute("dues", paymentService.getAllDues());
        m.addAttribute("recent", paymentService.recent());
        m.addAttribute("students", studentService.findAll());
        m.addAttribute("methods", PaymentMethod.values());
        m.addAttribute("collected", paymentService.totalCollected());
        m.addAttribute("totalDue", paymentService.totalDue());
        return "admin/payments";
    }

    @PostMapping("/payments")
    public String record(@RequestParam Long studentId, @RequestParam BigDecimal amount, @RequestParam PaymentMethod method,
                         @RequestParam(required = false) String note, RedirectAttributes ra) {
        var p = paymentService.record(studentId, amount, method, note);
        ra.addFlashAttribute("msg", "Payment recorded. Receipt " + p.getReceiptNo());
        return "redirect:/admin/payments";
    }

    @PostMapping("/payments/remind")
    public String remind(RedirectAttributes ra) {
        int n = paymentService.sendDueReminders();
        ra.addFlashAttribute("msg", "Reminders sent to " + n + " student(s). See the IntelliJ console for the SMS/Email log.");
        return "redirect:/admin/payments";
    }

    @GetMapping("/reports")
    public String reports(Model m) {
        m.addAttribute("batchRows", reportService.batchReports());
        m.addAttribute("progress", reportService.allStudentProgress());
        m.addAttribute("dues", paymentService.getAllDues());
        return "admin/reports";
    }
}
