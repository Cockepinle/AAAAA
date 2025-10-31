package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterDto {
    @Email @NotBlank
    private String email;

    @NotBlank
    private String name;

    @Pattern(regexp="^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$",
            message="Пароль: минимум 8, буква в верхнем регистре, цифра, спецсимвол")
    private String password;

    @NotBlank
    private String confirm;
}
