package com.example.demo.security;

import com.example.demo.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AppUserRepository users;

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> users.findByEmailIgnoreCase(username)
                .map(u -> User.withUsername(u.getEmail())
                        .password(u.getPasswordHash())
                        .authorities(u.getRoles().stream()
                                .map(r -> "ROLE_" + r.name())
                                .toArray(String[]::new))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Bean
    public PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Публичные ресурсы
                        .requestMatchers(
                                "/style.css",
                                "/images/**",
                                "/error",
                                "/login",
                                "/register",
                                "/register-page",
                                "/api/register",
                                "/api/login",
                                "/api/customers/**",
                                "/api/categories/**",
                                "/api/orders/**",      // ← добавь это
                                "/api/products/**"     // ← и это, если тоже дергаешь через API
                        ).permitAll()

                        .requestMatchers("/api/**").permitAll()

                        // Swagger
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/customers/**").permitAll()

                        // API
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/manager/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/api/user/**").hasAnyRole("USER", "MANAGER", "ADMIN")

                        // Доступ к страницам размеров
                        .requestMatchers("/sizes/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/categories/**").permitAll()

                        // MVC по ролям
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/manager/**").hasRole("MANAGER")
                        .requestMatchers("/user/**").hasRole("USER")

                        // Общие страницы
                        .requestMatchers("/", "/home", "/redirect").authenticated()
                        .requestMatchers("/products/view/**").hasAnyRole("USER", "MANAGER", "ADMIN")
                        .requestMatchers("/orders/create", "/orders/save").hasAnyRole("USER", "MANAGER", "ADMIN")
                        .requestMatchers("/orders/view/**").hasAnyRole("USER", "MANAGER", "ADMIN")
                        .anyRequest().authenticated()
                )

                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .permitAll()
                        .successHandler((request, response, authentication) -> {
                            var authorities = authentication.getAuthorities();
                            boolean isAdmin = authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                            boolean isManager = authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
                            boolean isUser = authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

                            if (isAdmin) {
                                response.sendRedirect("/products");
                            } else if (isManager) {
                                response.sendRedirect("/orders/view");
                            } else if (isUser) {
                                response.sendRedirect("/products/view");
                            } else {
                                response.sendRedirect("/home");
                            }
                        })
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )

                .exceptionHandling(e -> e.accessDeniedPage("/403"));

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authProvider(UserDetailsService uds, PasswordEncoder enc) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(uds);
        provider.setPasswordEncoder(enc);
        return provider;
    }
}
