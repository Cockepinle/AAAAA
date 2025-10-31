package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/admin/home")
    public String adminHome() {
        return "home"; // шаблон home.html
    }

    @GetMapping("/manager/home")
    public String managerHome() {
        return "manager"; // шаблон manager.html
    }

    @GetMapping("/user/home")
    public String userHome() {
        return "user"; // шаблон user.html
    }
}
