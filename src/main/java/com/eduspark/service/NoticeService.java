package com.eduspark.service;

import com.eduspark.exception.EduSparkException;
import com.eduspark.model.Notice;
import com.eduspark.repository.NoticeRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NoticeService extends BaseService<Notice, Long> {
    private final NoticeRepository noticeRepository;

    public NoticeService(NoticeRepository noticeRepository) { this.noticeRepository = noticeRepository; }

    @Override protected JpaRepository<Notice, Long> repo() { return noticeRepository; }
    @Override protected String entityName() { return "Notice"; }

    @Override
    protected void validate(Notice n) {
        if (n.getTitle() == null || n.getTitle().isBlank()) throw new EduSparkException("Notice title is required.");
    }

    public List<Notice> latest() { return noticeRepository.findTop10ByOrderByPostedOnDesc(); }
}
