package com.eduspark.service;

import com.eduspark.exception.EduSparkException;
import com.eduspark.model.Course;
import com.eduspark.repository.BatchRepository;
import com.eduspark.repository.CourseRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService extends BaseService<Course, Long> {
    private final CourseRepository courseRepository;
    private final BatchRepository batchRepository;

    public CourseService(CourseRepository courseRepository, BatchRepository batchRepository) {
        this.courseRepository = courseRepository;
        this.batchRepository = batchRepository;
    }

    @Override protected JpaRepository<Course, Long> repo() { return courseRepository; }
    @Override protected String entityName() { return "Course"; }

    @Override
    protected void validate(Course c) {
        if (c.getTitle() == null || c.getTitle().isBlank()) throw new EduSparkException("Course title is required");
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!batchRepository.findByCourseId(id).isEmpty())
            throw new EduSparkException("This course still has batches. Delete those batches first.");
        super.delete(id);
    }
}
