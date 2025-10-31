package com.example.demo.controller;

import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class AuthApiController {

    private final AuthenticationManager authenticationManager;
    private final UserService users;

    @PostMapping("/register")
    public Map<String, Object> register(@RequestParam String name,
                                        @RequestParam String email,
                                        @RequestParam String password,
                                        @RequestParam String confirm) {
        users.register(name, email, password, confirm);
        return Map.of("status", "ok", "message", "User registered");
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String email, @RequestParam String password) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        String role = auth.getAuthorities().iterator().next().getAuthority();
        String redirectUrl = switch (role) {
            case "ROLE_ADMIN" -> "/admin/home";
            case "ROLE_MANAGER" -> "/manager/home";
            default -> "/user/home";
        };

        return Map.of("status", "ok", "redirect", redirectUrl);
    }
}

