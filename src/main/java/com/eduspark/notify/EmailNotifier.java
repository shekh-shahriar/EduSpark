package com.eduspark.notify;

import com.eduspark.model.Student;
import org.springframework.stereotype.Component;

@Component
public class EmailNotifier implements Notifier {
    @Override public String channel() { return "Email"; }
    @Override public String addressOf(Student s) { return s.getEmail(); }
    @Override public void send(String to, String message) { System.out.println("[MAIL -> " + to + "] " + message); }
}
