package com.eduspark.notify;

import com.eduspark.model.Student;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationService {
    private final List<Notifier> notifiers;          // Spring injects every Notifier implementation

    public NotificationService(List<Notifier> notifiers) { this.notifiers = notifiers; }

    public void notifyStudent(Student student, String message) {
        for (Notifier n : notifiers) {               // polymorphic call
            n.send(n.addressOf(student), message);
        }
    }
}
