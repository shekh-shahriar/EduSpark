package com.eduspark.service;

import com.eduspark.exception.EduSparkException;
import com.eduspark.model.Batch;
import com.eduspark.model.Tutor;
import com.eduspark.repository.BatchRepository;
import com.eduspark.repository.TutorRepository;
import com.eduspark.repository.UserRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;

@Service
public class TutorService extends BaseService<Tutor, Long> {
    private final TutorRepository tutorRepository;
    private final BatchRepository batchRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public TutorService(TutorRepository tutorRepository, BatchRepository batchRepository,
                        UserRepository userRepository, PasswordEncoder encoder) {
        this.tutorRepository = tutorRepository;
        this.batchRepository = batchRepository;
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    @Override protected JpaRepository<Tutor, Long> repo() { return tutorRepository; }
    @Override protected String entityName() { return "Tutor"; }

    @Transactional
    public Tutor register(Tutor tutor) {
        AuthService.checkPassword(tutor.getPassword());
        if (userRepository.existsByEmail(tutor.getEmail()))
            throw new EduSparkException("Email already registered: " + tutor.getEmail());
        tutor.setPassword(encoder.encode(tutor.getPassword()));
        return save(tutor);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Tutor t = findById(id);
        for (Batch b : new ArrayList<>(t.getBatches())) {   // keep batches, just remove the tutor
            b.setTutor(null);
            batchRepository.save(b);
        }
        super.delete(id);
    }
}
