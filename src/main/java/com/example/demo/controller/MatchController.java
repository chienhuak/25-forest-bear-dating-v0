package com.example.demo.controller;

import com.example.demo.model.dto.*;
import com.example.demo.model.service.MatchService;

import jakarta.servlet.http.HttpSession;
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
 * 配對記錄查詢和配額狀態檢查等功能。使用 HttpSession 進行用戶身份驗證。
 */
@RestController
@RequestMapping("/api")
public class MatchController {
    
    /**
     * @brief 配對服務層
     */
    @Autowired
    private MatchService matchService;
    
    /**
     * @brief 獲取每日推薦候選人
     * @param session HTTP 工作階段，用於獲取當前用戶ID
     * @return ResponseEntity 包含候選人列表或錯誤訊息
     * 
     * 檢查用戶登入狀態和配額限制，返回符合條件的推薦候選人列表。
     * HTTP 狀態碼：200(成功), 401(未登入), 429(配額不足), 500(伺服器錯誤)
     */
    @GetMapping("/daily_matches")
    public ResponseEntity<?> getDailyMatches(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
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
     * @param session HTTP 工作階段，用於獲取當前用戶ID
     * @return ResponseEntity 包含滑動結果或錯誤訊息
     * 
     * 處理用戶的滑動操作(喜歡/拒絕)，檢查是否配對成功，返回相應結果。
     * HTTP 狀態碼：200(成功), 400(請求錯誤), 401(未登入)
     */
    @PostMapping("/swipe_action")
    public ResponseEntity<?> swipeAction(@Valid @RequestBody SwipeRequest request, 
                                       HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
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
     * @param session HTTP 工作階段，用於獲取當前用戶ID
     * @return ResponseEntity 包含配對記錄列表或錯誤訊息
     * 
     * 查詢當前用戶的所有有效配對記錄，返回配對對方的詳細資訊。
     * HTTP 狀態碼：200(成功), 401(未登入), 500(伺服器錯誤)
     */
    @GetMapping("/matches")
    public ResponseEntity<?> getUserMatches(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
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
     * @brief 獲取用戶的配額狀態
     * @param session HTTP 工作階段，用於獲取當前用戶ID
     * @return ResponseEntity 包含配額狀態或錯誤訊息
     * 
     * 檢查用戶的每日滑動配額是否充足，用於前端判斷是否可以繼續滑動。
     * HTTP 狀態碼：200(成功), 401(未登入), 500(伺服器錯誤)
     */
    @GetMapping("/quota_status")
    public ResponseEntity<?> getQuotaStatus(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(401).body("請先登入");
            }
            
            boolean hasQuota = matchService.hasQuota(userId);
            return ResponseEntity.ok(new QuotaStatusResponse(hasQuota));
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("獲取配額狀態失敗: " + e.getMessage());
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