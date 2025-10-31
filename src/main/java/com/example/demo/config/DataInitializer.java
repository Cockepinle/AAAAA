package com.example.demo.config;

import com.example.demo.model.AppUser;
import com.example.demo.model.Role;
import com.example.demo.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    @Bean
    public CommandLineRunner initUsers() {
        return args -> {
            upsert("admin@local",   "Admin#123",   "Admin",   Set.of(Role.ADMIN));
            upsert("manager@local", "Manager#123", "Manager", Set.of(Role.MANAGER));
            upsert("user@local",    "User#123",    "User",    Set.of(Role.USER));
        };
    }

    private void upsert(String email, String rawPassword, String name, Set<Role> roles) {
        AppUser u = users.findByEmailIgnoreCase(email).orElseGet(AppUser::new);
        u.setEmail(email);
        u.setName(name);
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setRoles(roles);
        users.save(u);
        System.out.println(" ensured user: " + email);
    }
}
