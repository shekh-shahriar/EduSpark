package com.eduspark.controller;

import com.eduspark.model.*;
import com.eduspark.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

/** Admin Portal: manage students, tutors, courses, batches and notices. */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private final StudentService studentService;
    private final TutorService tutorService;
    private final CourseService courseService;
    private final BatchService batchService;
    private final NoticeService noticeService;
    private final PaymentService paymentService;
    private final AttendanceService attendanceService;

    public AdminController(StudentService studentService, TutorService tutorService, CourseService courseService,
                           BatchService batchService, NoticeService noticeService, PaymentService paymentService,
                           AttendanceService attendanceService) {
        this.studentService = studentService;
        this.tutorService = tutorService;
        this.courseService = courseService;
        this.batchService = batchService;
        this.noticeService = noticeService;
        this.paymentService = paymentService;
        this.attendanceService = attendanceService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model m) {
        m.addAttribute("studentCount", studentService.count());
        m.addAttribute("tutorCount", tutorService.count());
        m.addAttribute("batchCount", batchService.count());
        m.addAttribute("collected", paymentService.totalCollected());
        m.addAttribute("totalDue", paymentService.totalDue());
        m.addAttribute("attendance", attendanceService.overallPercent());
        m.addAttribute("months", paymentService.lastMonths(6));
        m.addAttribute("batches", batchService.findAll());
        m.addAttribute("notices", noticeService.latest());
        return "admin/dashboard";
    }

    // ---------- students ----------
    @GetMapping("/students")
    public String students(Model m) {
        m.addAttribute("students", studentService.findAll());
        m.addAttribute("batches", batchService.findAll());
        return "admin/students";
    }

    @PostMapping("/students")
    public String addStudent(@RequestParam String name, @RequestParam String email, @RequestParam String password,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) String guardianName,
                             @RequestParam(required = false) String guardianPhone,
                             @RequestParam(required = false) String address,
                             @RequestParam(required = false) Long batchId, RedirectAttributes ra) {
        studentService.register(new Student(name, email, password, phone, guardianName, guardianPhone, address), batchId);
        ra.addFlashAttribute("msg", "Student added: " + name);
        return "redirect:/admin/students";
    }

    @PostMapping("/students/{id}/batch")
    public String changeBatch(@PathVariable Long id, @RequestParam(required = false) Long batchId, RedirectAttributes ra) {
        studentService.changeBatch(id, batchId);
        ra.addFlashAttribute("msg", "Batch updated.");
        return "redirect:/admin/students";
    }

    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes ra) {
        studentService.delete(id);
        ra.addFlashAttribute("msg", "Student deleted.");
        return "redirect:/admin/students";
    }

    // ---------- tutors ----------
    @GetMapping("/tutors")
    public String tutors(Model m) {
        m.addAttribute("tutors", tutorService.findAll());
        return "admin/tutors";
    }

    @PostMapping("/tutors")
    public String addTutor(@RequestParam String name, @RequestParam String email, @RequestParam String password,
                           @RequestParam(required = false) String phone, @RequestParam(required = false) String subject,
                           @RequestParam(required = false) String qualification, RedirectAttributes ra) {
        tutorService.register(new Tutor(name, email, password, phone, subject, qualification));
        ra.addFlashAttribute("msg", "Tutor added: " + name);
        return "redirect:/admin/tutors";
    }

    @PostMapping("/tutors/{id}/delete")
    public String deleteTutor(@PathVariable Long id, RedirectAttributes ra) {
        tutorService.delete(id);
        ra.addFlashAttribute("msg", "Tutor deleted.");
        return "redirect:/admin/tutors";
    }

    // ---------- courses ----------
    @GetMapping("/courses")
    public String courses(Model m) {
        m.addAttribute("courses", courseService.findAll());
        return "admin/courses";
    }

    @PostMapping("/courses")
    public String addCourse(@RequestParam String title, @RequestParam(required = false) String description,
                            @RequestParam BigDecimal fee, @RequestParam int durationMonths, RedirectAttributes ra) {
        courseService.save(new Course(title, description, fee, durationMonths));
        ra.addFlashAttribute("msg", "Course added: " + title);
        return "redirect:/admin/courses";
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes ra) {
        courseService.delete(id);
        ra.addFlashAttribute("msg", "Course deleted.");
        return "redirect:/admin/courses";
    }

    // ---------- batches ----------
    @GetMapping("/batches")
    public String batches(Model m) {
        m.addAttribute("batches", batchService.findAll());
        m.addAttribute("courses", courseService.findAll());
        m.addAttribute("tutors", tutorService.findAll());
        return "admin/batches";
    }

    @PostMapping("/batches")
    public String addBatch(@RequestParam String name, @RequestParam Long courseId,
                           @RequestParam(required = false) Long tutorId, @RequestParam int capacity, RedirectAttributes ra) {
        batchService.create(name, courseId, tutorId, capacity);
        ra.addFlashAttribute("msg", "Batch created: " + name);
        return "redirect:/admin/batches";
    }

    @PostMapping("/batches/{id}/delete")
    public String deleteBatch(@PathVariable Long id, RedirectAttributes ra) {
        batchService.delete(id);
        ra.addFlashAttribute("msg", "Batch deleted.");
        return "redirect:/admin/batches";
    }

    @GetMapping("/notices")
    public String notices(Model m) {
        m.addAttribute("notices", noticeService.latest());
        return "admin/notices";
    }

    @PostMapping("/notices")
    public String addNotice(@RequestParam String title, @RequestParam(required = false) String message, RedirectAttributes ra) {
        noticeService.save(new Notice(title, message));
        ra.addFlashAttribute("msg", "Notice posted.");
        return "redirect:/admin/notices";
    }

    @PostMapping("/notices/{id}/delete")
    public String deleteNotice(@PathVariable Long id, RedirectAttributes ra) {
        noticeService.delete(id);
        ra.addFlashAttribute("msg", "Notice deleted.");
        return "redirect:/admin/notices";
    }
}
