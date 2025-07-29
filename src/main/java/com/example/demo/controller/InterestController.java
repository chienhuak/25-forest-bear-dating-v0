package com.example.demo.controller;

import com.example.demo.model.entity.UserInterest;
import com.example.demo.model.service.InterestService;
import com.example.demo.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @file InterestController.java
 * @brief 用戶興趣 REST API 控制器
 * 
 * 提供用戶興趣相關的 RESTful API 端點，包含興趣查詢、新增和刪除等功能。
 * 使用 JWT 進行用戶身份驗證。
 */
@RestController
@RequestMapping("/api/interests")
@CrossOrigin(origins = {"http://localhost:9000", "http://127.0.0.1:9000"}, allowCredentials = "true")
public class InterestController {
    
    @Autowired
    private InterestService interestService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * @brief 從請求中提取用戶ID
     * @param request HTTP 請求
     * @return 用戶ID，如果無法獲取則返回 null
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                return jwtUtil.extractUserId(token);
            } catch (Exception e) {
                System.out.println("JWT token 解析失敗: " + e.getMessage());
                return null;
            }
        }
        return null;
    }
    
    /**
     * @brief 獲取用戶的所有興趣
     * @param request HTTP 請求，用於提取 JWT token
     * @return ResponseEntity 包含興趣列表或錯誤訊息
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getUserInterests(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "請先登入");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            List<String> interests = interestService.getUserInterests(userId);
            response.put("success", true);
            response.put("interests", interests);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "獲取興趣失敗: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * @brief 新增用戶興趣
     * @param request 包含興趣名稱的請求
     * @param httpRequest HTTP 請求，用於提取 JWT token
     * @return ResponseEntity 包含操作結果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addInterest(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "請先登入");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            String interestName = request.get("interestName");
            if (interestName == null || interestName.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "興趣名稱不能為空");
                return ResponseEntity.badRequest().body(response);
            }
            
            boolean success = interestService.addUserInterest(userId, interestName.trim());
            if (success) {
                response.put("success", true);
                response.put("message", "興趣新增成功");
            } else {
                response.put("success", false);
                response.put("message", "興趣已存在或新增失敗");
            }
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "新增興趣失敗: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * @brief 刪除用戶興趣
     * @param interestName 要刪除的興趣名稱
     * @param request HTTP 請求，用於提取 JWT token
     * @return ResponseEntity 包含操作結果
     */
    @DeleteMapping("/{interestName}")
    public ResponseEntity<Map<String, Object>> removeInterest(
            @PathVariable String interestName,
            HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                response.put("success", false);
                response.put("message", "請先登入");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            boolean success = interestService.removeUserInterest(userId, interestName);
            if (success) {
                response.put("success", true);
                response.put("message", "興趣刪除成功");
            } else {
                response.put("success", false);
                response.put("message", "興趣不存在或刪除失敗");
            }
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "刪除興趣失敗: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}