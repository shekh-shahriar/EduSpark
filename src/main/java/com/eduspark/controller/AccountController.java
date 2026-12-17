package com.eduspark.controller;

import com.eduspark.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account")
public class AccountController {
    private final AuthService authService;

    public AccountController(AuthService authService) { this.authService = authService; }

    @GetMapping("/password")
    public String page() { return "account/password"; }

    @PostMapping("/password")
    public String change(@RequestParam String oldPassword, @RequestParam String newPassword,
                         @RequestParam String confirm, HttpSession session, RedirectAttributes ra) {
        if (!newPassword.equals(confirm)) throw new IllegalArgumentException("New passwords do not match.");
        authService.changePassword((Long) session.getAttribute("userId"), oldPassword, newPassword);
        ra.addFlashAttribute("msg", "Password changed.");
        return "redirect:/account/password";
    }
}
