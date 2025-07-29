package com.example.demo.controller;

import com.example.demo.model.dto.UserRegistrationRequest;
import com.example.demo.model.dto.UserLoginRequest;
import com.example.demo.model.dto.UserResponse;
import com.example.demo.model.service.UserService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @file UserController.java
 * @brief 用戶 REST API 控制器
 * 
 * 提供用戶相關的 RESTful API 端點，包含註冊、登入、資料查詢和更新等功能。
 * 所有 API 回應都使用統一的 JSON 格式，包含成功狀態、消息和資料。
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*") // 開發環境允許跨域，生產環境應該配置具體域名
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * @brief 用戶註冊 API 端點
     * @param request 用戶註冊資訊，包含基本資料和偏好設定
     * @return ResponseEntity 包含註冊結果的 JSON 回應
     * 
     * 處理用戶註冊請求，包含輸入驗證、業務邏輯處理和錯誤處理。
     * 成功時返回 200 狀態碼和用戶資訊，失敗時返回相應的錯誤狀態碼。
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody UserRegistrationRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserResponse userResponse = userService.register(request);
            response.put("success", true);
            response.put("message", "註冊成功");
            response.put("user", userResponse);
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "系統錯誤，請稍後重試");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * @brief 用戶登入 API 端點
     * @param request 用戶登入資訊，包含用戶名和密碼
     * @return ResponseEntity 包含登入結果的 JSON 回應
     * 
     * 驗證用戶登入資訊，成功後返回用戶資訊。
     * 成功時返回 200 狀態碼，驗證失敗時返回 401 未授權。
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody UserLoginRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserResponse userResponse = userService.login(request);
            response.put("success", true);
            response.put("message", "登入成功");
            response.put("user", userResponse);
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "系統錯誤，請稍後重試");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * @brief 獲取用戶資料 API 端點
     * @param userId 用戶的唯一識別碼
     * @return ResponseEntity 包含用戶資訊的 JSON 回應
     * 
     * 根據用戶 ID 查詢用戶的基本資訊和偏好設定。
     * 成功時返回 200 狀態碼，用戶不存在時返回 404 找不到。
     */
    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getUserProfile(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserResponse userResponse = userService.getUserById(userId);
            response.put("success", true);
            response.put("user", userResponse);
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "系統錯誤，請稍後重試");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * @brief 更新用戶資料 API 端點
     * @param userId 要更新的用戶 ID
     * @param request 包含更新資訊的請求物件
     * @return ResponseEntity 包含更新結果的 JSON 回應
     * 
     * 部分更新用戶的基本資訊和偏好設定。
     * 成功時返回 200 狀態碼和更新後的用戶資訊。
     */
    @PutMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @PathVariable Long userId, 
            @Valid @RequestBody UserRegistrationRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserResponse userResponse = userService.updateProfile(userId, request);
            response.put("success", true);
            response.put("message", "資料更新成功");
            response.put("user", userResponse);
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "系統錯誤，請稍後重試");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * @brief 檢查用戶名可用性 API 端點
     * @param username 要檢查的用戶名
     * @return ResponseEntity 包含檢查結果的 JSON 回應
     * 
     * 在用戶註冊或更新用戶名前檢查是否可用。
     * 返回用戶名的可用性狀態和相應消息。
     */
    @GetMapping("/check-username/{username}")
    public ResponseEntity<Map<String, Object>> checkUsernameAvailability(@PathVariable String username) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean available = userService.isUsernameAvailable(username);
            response.put("available", available);
            response.put("message", available ? "用戶名可用" : "用戶名已被使用");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("available", false);
            response.put("message", "系統錯誤，請稍後重試");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * @brief 用戶登出 API 端點
     * @return ResponseEntity 包含登出結果的 JSON 回應
     * 
     * 簡單的登出功能，主要用於前端狀態管理。
     * 實際應用中可能需要清除 session 或 token。
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "登出成功");
        return ResponseEntity.ok(response);
    }
}