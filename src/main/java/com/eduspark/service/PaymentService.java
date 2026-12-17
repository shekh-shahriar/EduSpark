package com.eduspark.service;

import com.eduspark.dto.MonthlyCollection;
import com.eduspark.dto.StudentDue;
import com.eduspark.exception.PaymentException;
import com.eduspark.model.Payment;
import com.eduspark.model.PaymentMethod;
import com.eduspark.model.Student;
import com.eduspark.notify.NotificationService;
import com.eduspark.repository.PaymentRepository;
import com.eduspark.util.IdGenerator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class PaymentService extends BaseService<Payment, Long> {
    private final PaymentRepository paymentRepository;
    private final StudentService studentService;
    private final NotificationService notificationService;

    public PaymentService(PaymentRepository paymentRepository, StudentService studentService,
                          NotificationService notificationService) {
        this.paymentRepository = paymentRepository;
        this.studentService = studentService;
        this.notificationService = notificationService;
    }

    @Override protected JpaRepository<Payment, Long> repo() { return paymentRepository; }
    @Override protected String entityName() { return "Payment"; }

    // [OOP: Method overloading]
    @Transactional
    public Payment record(Long studentId, BigDecimal amount, PaymentMethod method, String note) {
        return record(studentId, amount, method, note, LocalDate.now());
    }

    @Transactional
    public Payment record(Long studentId, BigDecimal amount, PaymentMethod method, String note, LocalDate date) {
        Student s = studentService.findById(studentId);
        if (amount == null || amount.signum() <= 0) throw new PaymentException("Amount must be greater than zero.");
        BigDecimal due = getDue(s);
        if (amount.compareTo(due) > 0) throw new PaymentException("Amount exceeds the due balance (" + due + ").");
        Payment p = new Payment(s, amount, method, note);
        p.setPaymentDate(date);
        p.setReceiptNo(IdGenerator.receipt());
        Payment saved = save(p);
        notificationService.notifyStudent(s, "Payment received: " + amount + " (receipt " + saved.getReceiptNo() + "). Remaining due: " + due.subtract(amount));
        return saved;
    }

    public BigDecimal getTotalFee(Student s) {
        if (s.getBatch() == null || s.getBatch().getCourse() == null) return BigDecimal.ZERO;
        return s.getBatch().getCourse().getFee();
    }

    public BigDecimal getPaid(Long studentId) {
        BigDecimal sum = paymentRepository.sumByStudentId(studentId);
        return sum == null ? BigDecimal.ZERO : sum;
    }

    public BigDecimal getDue(Student s) { return getTotalFee(s).subtract(getPaid(s.getId())); }

    public List<Payment> historyOf(Long studentId) { return paymentRepository.findByStudentIdOrderByPaymentDateDescIdDesc(studentId); }
    public List<Payment> recent() { return paymentRepository.findTop20ByOrderByPaymentDateDescIdDesc(); }

    public BigDecimal totalCollected() {
        BigDecimal sum = paymentRepository.sumAll();
        return sum == null ? BigDecimal.ZERO : sum;
    }

    public List<StudentDue> getAllDues() {
        return studentService.findAll().stream()
                .map(s -> {
                    BigDecimal fee = getTotalFee(s), paid = getPaid(s.getId());
                    return new StudentDue(s, fee, paid, fee.subtract(paid));
                })
                .sorted((a, b) -> b.due().compareTo(a.due()))
                .collect(Collectors.toList());
    }

    public BigDecimal totalDue() {
        return getAllDues().stream().map(StudentDue::due).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Future-scope feature: automatic reminders (SMS + Email) for dues. Returns how many students were reminded. */
    public int sendDueReminders() {
        int count = 0;
        for (StudentDue d : getAllDues()) {
            if (d.due().signum() > 0) {
                notificationService.notifyStudent(d.student(), "Reminder: your due fee is " + d.due() + ". Please pay at the office.");
                count++;
            }
        }
        return count;
    }

    /** Analytics: collection for the last n months. */
    public List<MonthlyCollection> lastMonths(int n) {
        YearMonth now = YearMonth.now();
        List<String> labels = new ArrayList<>();
        List<BigDecimal> sums = new ArrayList<>();
        for (int i = n - 1; i >= 0; i--) {
            YearMonth ym = now.minusMonths(i);
            BigDecimal s = paymentRepository.sumBetween(ym.atDay(1), ym.atEndOfMonth());
            labels.add(ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            sums.add(s == null ? BigDecimal.ZERO : s);
        }
        BigDecimal max = sums.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        List<MonthlyCollection> result = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            int pct = max.signum() == 0 ? 0
                    : sums.get(i).multiply(BigDecimal.valueOf(100)).divide(max, 0, RoundingMode.HALF_UP).intValue();
            result.add(new MonthlyCollection(labels.get(i), sums.get(i), pct));
        }
        return result;
    }
}
