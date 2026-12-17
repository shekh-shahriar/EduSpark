package com.eduspark.service;

import com.eduspark.exception.EduSparkException;
import com.eduspark.exception.InvalidLoginException;
import com.eduspark.exception.ResourceNotFoundException;
import com.eduspark.model.Admin;
import com.eduspark.model.User;
import com.eduspark.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    public static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    /** Returns the logged-in user. The real type (Admin/Tutor/Student) is decided at runtime. */
    public User login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email == null ? "" : email.trim())
                .orElseThrow(() -> new InvalidLoginException("Wrong email or password."));
        if (!encoder.matches(rawPassword, user.getPassword()))
            throw new InvalidLoginException("Wrong email or password.");
        return user;
    }

    /** True only before the very first admin account exists (fresh database). */
    public boolean setupNeeded() { return userRepository.count() == 0; }

    @Transactional
    public Admin createFirstAdmin(String name, String email, String password, String phone) {
        if (!setupNeeded()) throw new EduSparkException("Setup is already completed. Please log in.");
        checkPassword(password);
        return userRepository.save(new Admin(name.trim(), email.trim(), encoder.encode(password), phone, "Owner"));
    }

    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User u = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!encoder.matches(oldPassword, u.getPassword())) throw new InvalidLoginException("Current password is wrong.");
        checkPassword(newPassword);
        u.setPassword(encoder.encode(newPassword));
        userRepository.save(u);
    }

    public static void checkPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH)
            throw new EduSparkException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
    }
}
