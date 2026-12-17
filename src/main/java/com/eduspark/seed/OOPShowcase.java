package com.eduspark.seed;

import com.eduspark.model.*;
import com.eduspark.repository.BatchRepository;
import com.eduspark.repository.CourseRepository;
import com.eduspark.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
@Order(2)
public class OOPShowcase implements CommandLineRunner {
    private final UserRepository userRepository;
    private final BatchRepository batchRepository;
    private final CourseRepository courseRepository;

    public OOPShowcase(UserRepository userRepository, BatchRepository batchRepository, CourseRepository courseRepository) {
        this.userRepository = userRepository;
        this.batchRepository = batchRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        line("EduSpark - OOP CONCEPTS LIVE DEMO");

        // 1. Inheritance + Polymorphism: one List<User>, three different behaviours
        System.out.println("\n[1] INHERITANCE + POLYMORPHISM (User -> Admin / Tutor / Student)");
        List<User> users = userRepository.findAll();
        for (User u : users) {
            System.out.printf("    %-8s %-18s dashboard=%-20s | %s%n", u.getRole(), u.getName(), u.getDashboardPath(), u.generateSummary());
        }

        // 2. Abstraction + Interface: different classes treated as the same Reportable type
        System.out.println("\n[2] INTERFACE (Reportable) - unrelated classes, same contract");
        List<Reportable> items = new ArrayList<>(users);
        items.addAll(batchRepository.findAll());
        items.addAll(courseRepository.findAll());
        for (Reportable r : items) System.out.println("    " + r.reportTitle() + ": " + r.generateSummary());

        // 3. Constructor overloading
        System.out.println("\n[3] CONSTRUCTOR OVERLOADING (Student has a short and a full constructor)");
        Student quick = new Student("Quick Student", "quick@example.com", "pw");
        Student full = new Student("Full Student", "full@example.com", "pw", "017", "Guardian", "018", "Dhaka");
        System.out.println("    short -> guardian=" + quick.getGuardianName() + " | full -> guardian=" + full.getGuardianName());

        // 4. Encapsulation: setters protect the data
        System.out.println("\n[4] ENCAPSULATION (setters validate data)");
        try {
            new Course("Bad Course", "", new java.math.BigDecimal("-5"), 1);
        } catch (IllegalArgumentException e) {
            System.out.println("    Course fee rejected -> " + e.getMessage());
        }

        // 5. Enum + static final
        System.out.println("\n[5] ENUM + STATIC FINAL");
        for (PaymentMethod m : PaymentMethod.values()) System.out.print("    " + m.getLabel());
        System.out.println("\n    Grade boundary A+ = " + Result.GRADE_A_PLUS + "%");

        // 6. Exception handling + 7. Generics (see source)
        System.out.println("\n[6] CUSTOM EXCEPTIONS: ScheduleConflictException, BatchFullException, PaymentException, ...");
        System.out.println("[7] GENERICS: BaseService<T, ID> is reused by Student/Tutor/Course/Batch/Payment/... services");
        line("Open http://localhost:8080 in your browser");
    }

    private void line(String text) {
        System.out.println("\n=================================================");
        System.out.println("  " + text);
        System.out.println("=================================================");
    }
}
