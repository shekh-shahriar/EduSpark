package com.eduspark.notify;

import com.eduspark.model.Student;

public interface Notifier {
    String channel();
    String addressOf(Student student);
    void send(String to, String message);
}
