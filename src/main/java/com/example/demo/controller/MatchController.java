package com.example.demo.controller;

import com.example.demo.model.dto.*;
import com.example.demo.model.service.MatchService;
import com.example.demo.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @file MatchController.java
 * @brief 配對相關 REST API 控制器
 * 
 * 提供配對系統的 RESTful API 端點，包含每日推薦獲取、滑動操作處理、
 * 配對記錄查詢和配額狀態檢查等功能。使用 JWT 進行用戶身份驗證。
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:9000", "http://127.0.0.1:9000"}, allowCredentials = "true")
public class MatchController {
    
    /**
     * @brief 配對服務層
     */
    @Autowired
    private MatchService matchService;
    
    /**
     * @brief JWT 工具類
     */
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
     * @brief 獲取每日推薦候選人
     * @param request HTTP 請求，用於提取 JWT token
     * @return ResponseEntity 包含候選人列表或錯誤訊息
     * 
     * 從 JWT token 中提取用戶ID，檢查配額限制，返回符合條件的推薦候選人列表。
     * HTTP 狀態碼：200(成功), 401(未登入), 429(配額不足), 500(伺服器錯誤)
     */
    @GetMapping("/daily_matches")
    public ResponseEntity<?> getDailyMatches(HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                return ResponseEntity.status(401).body("請先登入");
            }
            
            if (!matchService.hasQuota(userId)) {
                return ResponseEntity.status(429).body("今日配對額度已用完");
            }
            
            List<CandidateResponse> candidates = matchService.getCandidates(userId);
            return ResponseEntity.ok(candidates);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("獲取推薦用戶失敗: " + e.getMessage());
        }
    }
    
    /**
     * @brief 處理滑動操作請求
     * @param request 滑動請求資料，包含目標用戶ID和操作類型
     * @param httpRequest HTTP 請求，用於提取 JWT token
     * @return ResponseEntity 包含滑動結果或錯誤訊息
     * 
     * 處理用戶的滑動操作(喜歡/拒絕)，檢查是否配對成功，返回相應結果。
     * HTTP 狀態碼：200(成功), 400(請求錯誤), 401(未登入)
     */
    @PostMapping("/swipe_action")
    public ResponseEntity<?> swipeAction(@Valid @RequestBody SwipeRequest request, 
                                       HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(401).body("請先登入");
            }
            
            SwipeResponse response = matchService.processSwipe(userId, request);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(400).body("操作失敗: " + e.getMessage());
        }
    }
    
    /**
     * @brief 獲取用戶的所有配對記錄
     * @param request HTTP 請求，用於提取 JWT token
     * @return ResponseEntity 包含配對記錄列表或錯誤訊息
     * 
     * 查詢當前用戶的所有有效配對記錄，返回配對對方的詳細資訊。
     * HTTP 狀態碼：200(成功), 401(未登入), 500(伺服器錯誤)
     */
    @GetMapping("/matches")
    public ResponseEntity<?> getUserMatches(HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                return ResponseEntity.status(401).body("請先登入");
            }
            
            List<MatchResponse> matches = matchService.getUserMatches(userId);
            return ResponseEntity.ok(matches);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("獲取配對記錄失敗: " + e.getMessage());
        }
    }
    
    /**
     * @brief 獲取用戶的配額狀態和詳細資訊
     * @param request HTTP 請求，用於提取 JWT token
     * @return ResponseEntity 包含配額詳細資訊或錯誤訊息
     * 
     * 從 JWT token 中提取用戶ID，返回用戶的詳細額度資訊。
     * HTTP 狀態碼：200(成功), 401(未登入), 500(伺服器錯誤)
     */
    @GetMapping("/quota_status")
    public ResponseEntity<?> getQuotaStatus(HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                return ResponseEntity.status(401).body("請先登入");
            }
            
            java.util.Map<String, Object> quotaInfo = matchService.getQuotaInfo(userId);
            return ResponseEntity.ok(quotaInfo);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("獲取配額狀態失敗: " + e.getMessage());
        }
    }
    
    /**
     * @brief 使用額度獲取新的推薦用戶
     * @param requestBody 請求體（可包含要使用的額度數量）
     * @param request HTTP 請求，用於提取 JWT token
     * @return ResponseEntity 包含新推薦用戶或錯誤訊息
     * 
     * 使用10點額度獲取10位新的推薦用戶。
     * HTTP 狀態碼：200(成功), 400(額度不足), 401(未登入), 500(伺服器錯誤)
     */
    @PostMapping("/use_quota")
    public ResponseEntity<?> useQuota(
            @RequestBody(required = false) java.util.Map<String, Object> requestBody,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                return ResponseEntity.status(401).body("請先登入");
            }
            
            List<CandidateResponse> newCandidates = matchService.useQuotaGetCandidates(userId);
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            
            response.put("success", true);
            response.put("message", "成功獲取新的推薦用戶");
            response.put("candidates", newCandidates);
            response.put("quotaInfo", matchService.getQuotaInfo(userId));
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            java.util.Map<String, Object> errorResponse = new java.util.HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            try {
                Long userId = getUserIdFromRequest(request);
                if (userId != null) {
                    errorResponse.put("quotaInfo", matchService.getQuotaInfo(userId));
                }
            } catch (Exception ignored) {}
            
            return ResponseEntity.status(400).body(errorResponse);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("使用額度失敗: " + e.getMessage());
        }
    }
    
    /**
     * @brief 配額狀態回應物件
     * 
     * 用於封裝用戶配額狀態的內部類別。
     */
    public static class QuotaStatusResponse {
        /**
         * @brief 是否還有配額的標記
         */
        private boolean hasQuota;
        
        /**
         * @brief 建構子
         * @param hasQuota 是否還有配額
         */
        public QuotaStatusResponse(boolean hasQuota) {
            this.hasQuota = hasQuota;
        }
        
        /**
         * @brief 獲取配額狀態
         * @return 是否還有配額
         */
        public boolean isHasQuota() { return hasQuota; }
        
        /**
         * @brief 設定配額狀態
         * @param hasQuota 是否還有配額
         */
        public void setHasQuota(boolean hasQuota) { this.hasQuota = hasQuota; }
    }
}