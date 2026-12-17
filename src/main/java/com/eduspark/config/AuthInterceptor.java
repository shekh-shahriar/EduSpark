package com.eduspark.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        HttpSession session = req.getSession(false);
        String role = session == null ? null : (String) session.getAttribute("role");
        String path = req.getRequestURI();
        if (path.startsWith("/account")) {
            if (role == null) { res.sendRedirect("/login"); return false; }
            return true;
        }
        String required = path.startsWith("/admin") ? "ADMIN" : path.startsWith("/tutor") ? "TUTOR" : "STUDENT";
        if (role == null || !role.equals(required)) {
            res.sendRedirect("/login");
            return false;
        }
        return true;
    }
}
