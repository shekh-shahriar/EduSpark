package com.eduspark.notify;

import com.eduspark.model.Student;
import org.springframework.stereotype.Component;

@Component
public class SmsNotifier implements Notifier {
    @Override public String channel() { return "SMS"; }
    @Override public String addressOf(Student s) { return s.getPhone(); }
    @Override public void send(String to, String message) { System.out.println("[SMS  -> " + to + "] " + message); }
}
