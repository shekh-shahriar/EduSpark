package com.eduspark.service;

import com.eduspark.exception.ScheduleConflictException;
import com.eduspark.model.Batch;
import com.eduspark.model.ClassSchedule;
import com.eduspark.repository.ScheduleRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ScheduleService extends BaseService<ClassSchedule, Long> {

    // [OOP: static final constants]
    public static final List<DayOfWeek> WORKING_DAYS = List.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY,
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY);
    public static final List<String> ROOMS = List.of("Room 101", "Room 102", "Room 201");
    private static final LocalTime DAY_START = LocalTime.of(8, 0);
    private static final LocalTime DAY_END = LocalTime.of(21, 0);

    /** [OOP: Anonymous inner class] sorts classes by weekday (Sat first) then by start time. */
    private static final Comparator<ClassSchedule> BY_WEEK_TIME = new Comparator<>() {
        @Override
        public int compare(ClassSchedule a, ClassSchedule b) {
            int d = Integer.compare(order(a.getDay()), order(b.getDay()));
            return d != 0 ? d : a.getStartTime().compareTo(b.getStartTime());
        }
    };

    private static int order(DayOfWeek d) { return (d.getValue() + 1) % 7; }

    /** [OOP: Static nested class] one candidate time slot used by the auto-scheduler. */
    public static class TimeSlot {
        private final DayOfWeek day;
        private final LocalTime start;
        private final LocalTime end;

        public TimeSlot(DayOfWeek day, LocalTime start, int minutes) {
            this.day = day;
            this.start = start;
            this.end = start.plusMinutes(minutes);
        }
        public DayOfWeek getDay() { return day; }
        public LocalTime getStart() { return start; }
        public LocalTime getEnd() { return end; }
    }

    private final ScheduleRepository scheduleRepository;
    private final BatchService batchService;

    public ScheduleService(ScheduleRepository scheduleRepository, BatchService batchService) {
        this.scheduleRepository = scheduleRepository;
        this.batchService = batchService;
    }

    @Override protected JpaRepository<ClassSchedule, Long> repo() { return scheduleRepository; }
    @Override protected String entityName() { return "Class schedule"; }

    public List<ClassSchedule> findAllSorted() {
        List<ClassSchedule> list = new ArrayList<>(findAll());
        list.sort(BY_WEEK_TIME);
        return list;
    }

    public List<ClassSchedule> findForBatch(Long batchId) {
        List<ClassSchedule> list = new ArrayList<>(scheduleRepository.findByBatchId(batchId));
        list.sort(BY_WEEK_TIME);
        return list;
    }

    public List<ClassSchedule> findForTutor(Long tutorId) {
        List<ClassSchedule> list = new ArrayList<>(scheduleRepository.findByBatchTutorId(tutorId));
        list.sort(BY_WEEK_TIME);
        return list;
    }

    /** Manual entry: rejected if it clashes with anything. */
    @Transactional
    public ClassSchedule addManual(Long batchId, DayOfWeek day, LocalTime start, LocalTime end, String room) {
        if (!end.isAfter(start)) throw new ScheduleConflictException("End time must be after start time.");
        ClassSchedule cs = new ClassSchedule(batchService.findById(batchId), day, start, end, room);
        findConflict(cs).ifPresent(msg -> { throw new ScheduleConflictException(msg); });
        return save(cs);
    }

    /** Automatic entry: finds the first free day/time/room for this batch. */
    @Transactional
    public ClassSchedule autoSchedule(Long batchId, int minutes) {
        Batch batch = batchService.findById(batchId);
        Set<DayOfWeek> usedDays = scheduleRepository.findByBatchId(batchId).stream()
                .map(ClassSchedule::getDay).collect(Collectors.toSet());

        for (TimeSlot slot : candidateSlots(minutes)) {
            if (usedDays.contains(slot.getDay())) continue;      // spread classes over different days
            for (String room : ROOMS) {
                ClassSchedule candidate = new ClassSchedule(batch, slot.getDay(), slot.getStart(), slot.getEnd(), room);
                if (findConflict(candidate).isEmpty()) return save(candidate);
            }
        }
        throw new ScheduleConflictException("No free slot found. Remove a class or add rooms.");
    }

    private List<TimeSlot> candidateSlots(int minutes) {
        List<TimeSlot> slots = new ArrayList<>();
        for (DayOfWeek day : WORKING_DAYS) {
            for (LocalTime t = DAY_START; !t.plusMinutes(minutes).isAfter(DAY_END); t = t.plusMinutes(60)) {
                slots.add(new TimeSlot(day, t, minutes));
            }
        }
        return slots;
    }

    /** Returns a message describing the clash, or empty if the slot is free. */
    private Optional<String> findConflict(ClassSchedule c) {
        for (ClassSchedule e : scheduleRepository.findByDay(c.getDay())) {
            if (!c.overlaps(e)) continue;
            if (Objects.equals(e.getBatch().getId(), c.getBatch().getId()))
                return Optional.of("This batch already has a class at that time.");
            if (c.getTutor() != null && e.getTutor() != null && Objects.equals(c.getTutor().getId(), e.getTutor().getId()))
                return Optional.of("Tutor " + c.getTutor().getName() + " is already teaching " + e.getBatch().getName() + " at that time.");
            if (e.getRoom().equalsIgnoreCase(c.getRoom()))
                return Optional.of(c.getRoom() + " is already booked by " + e.getBatch().getName() + ".");
        }
        return Optional.empty();
    }
}
