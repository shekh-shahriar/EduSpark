package com.eduspark.controller;

import com.eduspark.model.User;
import com.eduspark.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @GetMapping("/")
    public String home(HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (role == null) return "redirect:/login";
        return "redirect:/" + role.toLowerCase() + "/dashboard";
    }

    @GetMapping("/login")
    public String loginPage() { return authService.setupNeeded() ? "redirect:/setup" : "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password, HttpSession session) {
        User user = authService.login(email, password);
        session.setAttribute("userId", user.getId());
        session.setAttribute("role", user.getRole().name());
        session.setAttribute("userName", user.getName());
        return "redirect:" + user.getDashboardPath();      // [OOP: Polymorphism] each subclass gives its own path
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
