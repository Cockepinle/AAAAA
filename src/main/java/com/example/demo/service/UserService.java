package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.AppUserRepository;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service @RequiredArgsConstructor
public class UserService {
    private final AppUserRepository repo;
    private final PasswordEncoder enc;

    public AppUser register(String name, String email, String rawPassword, String confirm) {
        if (!rawPassword.equals(confirm))
            throw new IllegalArgumentException("Пароли не совпадают");
        if (repo.existsByEmail(email))
            throw new IllegalArgumentException("Email уже используется");
        if (!rawPassword.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$"))
            throw new IllegalArgumentException("Пароль слишком простой");

        AppUser u = new AppUser();
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(enc.encode(rawPassword));
        u.setRoles(Set.of(Role.USER));
        return repo.save(u);
    }
}
