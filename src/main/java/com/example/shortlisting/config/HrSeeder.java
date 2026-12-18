package com.example.shortlisting.config;

import com.example.shortlisting.model.enums.Role;
import com.example.shortlisting.repository.UserRepository;
import com.example.shortlisting.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** HR cannot self-register: the account is created from HR_EMAIL / HR_PASSWORD on startup. */
@Configuration
public class HrSeeder {
    @Bean
    CommandLineRunner seedHr(AuthService auth, UserRepository users,
                             @Value("${HR_EMAIL:}") String email, @Value("${HR_PASSWORD:}") String password) {
        return args -> {
            if (!email.isBlank() && !password.isBlank() && !users.existsByEmailIgnoreCase(email)) {
                auth.create("HR Manager", email, password, Role.HR);
            }
        };
    }
}
