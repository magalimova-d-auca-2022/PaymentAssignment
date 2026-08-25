package com.example.assignment.config;

import com.example.assignment.entity.User;
import com.example.assignment.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeDatabase(UserRepository userRepository) {
        return args -> {
            if (userRepository.findByUsername("test").isEmpty()) {

                BCryptPasswordEncoder passwordEncoder =
                        new BCryptPasswordEncoder();

                User user = new User();
                user.setUsername("test");
                user.setPasswordHash(
                        passwordEncoder.encode("password")
                );
                user.setBalance(new BigDecimal("8.00"));
                user.setFailedLoginAttempts(0);
                user.setBlockedUntil(null);

                userRepository.save(user);

                System.out.println("Test user created: test / password");
            }
        };
    }
}