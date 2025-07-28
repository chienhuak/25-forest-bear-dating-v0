package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @file PageController.java
 * @brief 頁面路由控制器
 * 
 * 負責處理網頁路由，返回相應的 Thymeleaf 模板。
 * 提供應用程式的主要頁面導向功能。
 */
@Controller
public class PageController {
    
    /**
     * @brief 主頁路由
     * @return 返回主頁模板名稱
     * 
     * 處理根路徑請求，導向應用程式主頁。
     */
    @GetMapping("/")
    public String index() {
        return "index"; // 對應到 templates/index.html（不用副檔名）
    }

    /**
     * @brief 個人資料頁路由
     * @return 返回個人資料頁模板名稱
     * 
     * 處理個人資料頁面請求，顯示用戶資訊和偏好設定。
     */
    @GetMapping("/profile")
    public String profile() {
        return "profile"; // 對應到 templates/profile.html
    }
    
    /**
     * @brief 認證頁路由
     * @return 返回認證頁模板名稱
     * 
     * 處理用戶認證頁面請求，提供登入和註冊功能。
     */
    @GetMapping("/auth")
    public String auth() {
        return "auth"; // 對應到 templates/auth.html
    }
}

