[README.md](https://github.com/user-attachments/files/36483352/README.md)
# EduSpark: Integrated Coaching Management System
Java 17 + Spring Boot 3 + Spring Data JPA + MySQL + Thymeleaf (HTML/CSS/JS)

## Run in IntelliJ IDEA
1. Install and start MySQL (default port 3306). The database `eduspark` is created automatically.
2. IntelliJ: File > Open > select this folder (the one with `pom.xml`) > "Open as Project". Wait for Maven to download dependencies. Use JDK 17 or newer (File > Project Structure > SDK).
3. Open `src/main/resources/application.properties` and set `spring.datasource.password` (and username/port if different).
4. Run `EduSparkApplication` (green play button).
5. Browser: http://localhost:8080 . On the very first run it opens a setup page where you create the owner (Admin) account. No demo data and no default passwords exist.
6. Log in as Admin, then add Courses > Tutors > Batches > Students > Routine. Tutors and Students log in with the email and password the Admin gave them (everyone can change it from the Password link).
7. The IntelliJ console prints an OOP summary at start-up and the SMS/Email notification log.

To reset everything: `DROP DATABASE eduspark;` and run again.

## Slide features -> code
| Slide feature | Where |
|---|---|
| Automated scheduling (conflict-free) | `ScheduleService`, `AdminScheduleController`, `ClassSchedule.overlaps()` |
| Student records | `Student`, `StudentService`, `AdminController` |
| Student portal (routine, notices, results, dues) | `StudentController`, `templates/student` |
| Payment tracking (fees, dues, history) | `Payment`, `PaymentService`, `AdminFinanceController` |
| Progress reporting (attendance + exams) | `AttendanceService`, `ResultService`, `ReportService` |
| Admin portal | `AdminController`, `templates/admin` |
| Tutor portal (classes, attendance, marks, feedback) | `TutorController`, `templates/tutor` |
| Role-based access ("each role sees only what it needs") | `AuthInterceptor`, `AuthService` |
| Notices | `Notice`, `NoticeService` |
| Future scope done: SMS/Email alerts | `notify` package (console simulation) |
| Future scope done: bKash/Nagad/Card as payment methods | `PaymentMethod` (recorded, no live gateway) |
| Future scope done: analytics dashboard | `AdminController.dashboard`, `PaymentService.lastMonths` |
| Future scope NOT built: Parent app, real payment gateway, real SMS | |

## OOP concepts -> code
| Concept | Where |
|---|---|
| Abstraction | `abstract class User`, `abstract class BaseService<T,ID>`, `interface Reportable` |
| Encapsulation | private fields + getters/setters everywhere; validating setters in `Course.setFee`, `Result.setMarks` |
| Inheritance | `Admin`, `Tutor`, `Student extends User`; every service extends `BaseService`; all exceptions extend `EduSparkException` |
| Polymorphism (overriding) | `getRole()`, `getDashboardPath()`, `generateSummary()`; `Notifier` with `SmsNotifier`/`EmailNotifier`; login redirect in `AuthController` |
| Polymorphism (overloading) | `StudentService.register(...)`, `PaymentService.record(...)`, `Student` constructors |
| Interface + default method | `Reportable`, `Notifier`, `AuthInterceptor implements HandlerInterceptor` |
| Generics | `BaseService<T, ID>` |
| Composition / aggregation / association | `Batch` has `Course`, `Tutor`, `Students`; `Tutor` has `Batches`; `Student` has `Batch` |
| Enum | `Role`, `PaymentMethod` (fields + constructor), `AttendanceStatus` |
| static / final | `IdGenerator` (final class, private constructor), `ScheduleService.WORKING_DAYS`, `Result.GRADE_*` |
| Constructor chaining (`this`, `super`) | `Student`, `Admin`, `Tutor` |
| Exception handling | `exception` package + `GlobalExceptionHandler` |
| Nested / anonymous classes, lambdas, streams | `ScheduleService.TimeSlot`, `ScheduleService.BY_WEEK_TIME`, `ReportService`, `PaymentService` |
| equals / hashCode / toString overriding | `User`, `Batch` |
| Records | `dto` package |
