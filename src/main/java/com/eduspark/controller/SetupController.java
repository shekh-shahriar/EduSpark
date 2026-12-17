package com.eduspark.controller;

import com.eduspark.service.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SetupController {
    private final AuthService authService;

    public SetupController(AuthService authService) { this.authService = authService; }

    @GetMapping("/setup")
    public String page() { return authService.setupNeeded() ? "setup" : "redirect:/login"; }

    @PostMapping("/setup")
    public String create(@RequestParam String name, @RequestParam String email, @RequestParam String password,
                         @RequestParam String confirm, @RequestParam(required = false) String phone, RedirectAttributes ra) {
        if (!password.equals(confirm)) throw new IllegalArgumentException("Passwords do not match.");
        authService.createFirstAdmin(name, email, password, phone);
        ra.addFlashAttribute("msg", "Admin account created. Please log in.");
        return "redirect:/login";
    }
}
