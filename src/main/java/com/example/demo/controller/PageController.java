package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    
    @GetMapping("/")
    public String index() {
        return "index"; // 對應到 templates/index.html（不用副檔名）
    }

    @GetMapping("/profile")
    public String profile() {
        return "profile"; // 對應到 templates/profile.html
    }
}

