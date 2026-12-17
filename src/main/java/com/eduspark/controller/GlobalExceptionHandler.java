package com.eduspark.controller;

import com.eduspark.exception.EduSparkException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ModelAttribute
    public void showFlashError(HttpSession session, Model model) {
        Object e = session.getAttribute("flashError");
        if (e != null) {
            model.addAttribute("error", e);
            session.removeAttribute("flashError");
        }
    }

    @ExceptionHandler(EduSparkException.class)
    public String handleApp(EduSparkException ex, HttpServletRequest req) { return back(req, ex.getMessage()); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDb(DataIntegrityViolationException ex, HttpServletRequest req) {
        return back(req, "This record is linked to other data or already exists, so the action was not completed.");
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public String handleBadInput(Exception ex, HttpServletRequest req) { return back(req, "Some input is missing or in the wrong format."); }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegal(IllegalArgumentException ex, HttpServletRequest req) { return back(req, ex.getMessage()); }

    private String back(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashError", message);
        String ref = req.getHeader("Referer");
        boolean sameGetPage = ref != null && "GET".equals(req.getMethod()) && ref.endsWith(req.getRequestURI());
        return "redirect:" + (ref == null || sameGetPage ? "/" : ref);
    }
}
