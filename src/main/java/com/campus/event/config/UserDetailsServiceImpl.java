package com.campus.event.config;

import com.campus.event.model.entity.Student;
import com.campus.event.repository.StudentRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    private String encodedAdminPassword;

    @PostConstruct
    public void init() {
        this.encodedAdminPassword = passwordEncoder.encode(adminPassword);
        logger.info("Admin credentials loaded: username={}, encoded password length={}", adminUsername, encodedAdminPassword.length());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.info("loadUserByUsername called for username={}", username);

        // Check if it's admin
        if (adminUsername.equals(username)) {
            logger.info("Admin login attempt detected for username={}", username);
            return User.builder()
                    .username(adminUsername)
                    .password(encodedAdminPassword)
                    .roles("ADMIN")
                    .build();
        }

        // Else, find student
        Student student = studentRepository.findByEmail(username).orElse(null);
        if (student == null) {
            logger.warn("Student user not found for username={}", username);
            throw new UsernameNotFoundException("User not found");
        }

        logger.info("Student user found: email={}", student.getEmail());
        return User.builder()
                .username(student.getEmail())
                .password(student.getPassword())
                .roles("STUDENT")
                .build();
    }
}