package com.eduspark.controller;

import com.eduspark.model.ClassSchedule;
import com.eduspark.service.BatchService;
import com.eduspark.service.ScheduleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Controller
@RequestMapping("/admin/schedules")
public class AdminScheduleController {
    private final ScheduleService scheduleService;
    private final BatchService batchService;

    public AdminScheduleController(ScheduleService scheduleService, BatchService batchService) {
        this.scheduleService = scheduleService;
        this.batchService = batchService;
    }

    @GetMapping
    public String page(Model m) {
        m.addAttribute("schedules", scheduleService.findAllSorted());
        m.addAttribute("batches", batchService.findAll());
        m.addAttribute("days", ScheduleService.WORKING_DAYS);
        m.addAttribute("rooms", ScheduleService.ROOMS);
        return "admin/schedules";
    }

    @PostMapping
    public String add(@RequestParam Long batchId, @RequestParam DayOfWeek day,
                      @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime start,
                      @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime end,
                      @RequestParam String room, RedirectAttributes ra) {
        ClassSchedule cs = scheduleService.addManual(batchId, day, start, end, room);
        ra.addFlashAttribute("msg", "Class added: " + cs.generateSummary());
        return "redirect:/admin/schedules";
    }

    @PostMapping("/auto")
    public String auto(@RequestParam Long batchId, @RequestParam(defaultValue = "90") int minutes, RedirectAttributes ra) {
        ClassSchedule cs = scheduleService.autoSchedule(batchId, minutes);
        ra.addFlashAttribute("msg", "Auto-scheduled: " + cs.generateSummary());
        return "redirect:/admin/schedules";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        scheduleService.delete(id);
        ra.addFlashAttribute("msg", "Class removed.");
        return "redirect:/admin/schedules";
    }
}
