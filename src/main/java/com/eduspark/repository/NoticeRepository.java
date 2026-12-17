package com.eduspark.repository;

import com.eduspark.model.Notice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    List<Notice> findTop10ByOrderByPostedOnDesc();
}
