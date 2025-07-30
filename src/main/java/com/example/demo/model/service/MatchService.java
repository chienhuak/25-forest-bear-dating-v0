package com.example.demo.model.service;

import com.example.demo.model.entity.*;
import com.example.demo.model.repository.*;
import com.example.demo.model.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @file MatchService.java
 * @brief 配對服務類別
 * 
 * 負責配對系統的核心業務邏輯，包含候選人獲取、滑動操作處理、
 * 配對判斷、配額管理和配對記錄管理等功能。
 * 整合推薦引擎和資料存取層，提供完整的配對服務。
 */
@Service
public class MatchService {
    
    /**
     * @brief 用戶資料存取層
     */
    @Autowired
    private UserRepository userRepository;
    
    /**
     * @brief 用戶偏好資料存取層
     */
    @Autowired
    private UserPreferenceRepository userPreferenceRepository;
    
    /**
     * @brief 滑動記錄資料存取層
     */
    @Autowired
    private SwipeRecordRepository swipeRecordRepository;
    
    /**
     * @brief 配對記錄資料存取層
     */
    @Autowired
    private MatchRecordRepository matchRecordRepository;
    
    /**
     * @brief 推薦引擎服務
     */
    @Autowired
    private RecommendationEngine recommendationEngine;
    
    /**
     * @brief 用戶每日額度服務
     */
    @Autowired
    private UserDailyQuotaService quotaService;
    
    /**
     * @brief 用戶顯示記錄資料存取層
     */
    @Autowired
    private com.example.demo.model.repository.UserDisplayRecordRepository userDisplayRecordRepository;
    
    // /**
    //  * @brief 每日滑動配額限制（測試期間增加到100次）
    //  */
    // private static final int DAILY_SWIPE_LIMIT = 100;
    
    /**
     * @brief 檢查用戶是否還有今日推薦額度
     * @param userId 用戶的唯一識別碼
     * @return true 如果還有額度，false 如果已用完
     * 
     * 檢查用戶今日是否還有足夠額度獲取推薦用戶（需要10點）。
     */
    public boolean hasQuota(Long userId) {
        return quotaService.hasEnoughQuota(userId, 10);
    }
    
    // /**
    //  * @brief 檢查用戶是否還有今日滑動配額（保留原始功能）
    //  * @param userId 用戶的唯一識別碼
    //  * @return true 如果還有配額，false 如果已用完
    //  * 
    //  * 計算用戶在當日的滑動次數，與每日配額限制進行比較。
    //  */
    // public boolean hasSwipeQuota(Long userId) {
    //     LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
    //     long todaySwipeCount = swipeRecordRepository.countBySwiperidAndCreatedAtAfter(userId, startOfDay);
    //     return todaySwipeCount < DAILY_SWIPE_LIMIT;
    // }
    
    /**
     * @brief 使用額度獲取推薦候選人列表
     * @param userId 用戶的唯一識別碼
     * @return 候選人資訊回應列表
     * @throws RuntimeException 當配額不足、用戶不存在或偏好設定不存在時
     * 
     * 使用10點額度，獲取10位新的推薦候選人。
     * 會記錄已顯示的用戶避免重複推薦。
     */
    @Transactional
    public List<CandidateResponse> useQuotaGetCandidates(Long userId) {
        // 檢查並扣除額度
        if (quotaService.useQuota(userId) == null) {
            throw new RuntimeException("額度不足，無法獲取更多推薦");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用戶不存在"));
            
        UserPreference preferences = userPreferenceRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("用戶偏好設定不存在"));
        
        // 獲取10位新的推薦候選人（排除已顯示過的）
        List<User> candidates = recommendationEngine.getNewCandidates(user, preferences, 10);
        
        if (candidates.isEmpty()) {
            throw new RuntimeException("暫無新的推薦用戶，請稍後再試");
        }
        
        // 記錄這些用戶已被顯示
        recordDisplayedUsers(userId, candidates);
        
        return candidates.stream()
            .map(this::convertToCandidateResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * @brief 獲取推薦候選人列表（不扣除額度，用於首次載入）
     * @param userId 用戶的唯一識別碼
     * @return 候選人資訊回應列表
     * @throws RuntimeException 當配額不足、用戶不存在或偏好設定不存在時
     * 
     * 檢查配額狀態，獲取用戶偏好，調用推薦引擎獲取候選人，
     * 並轉換為回應格式。不會扣除額度。
     */
    public List<CandidateResponse> getCandidates(Long userId) {        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用戶不存在"));
            
        UserPreference preferences = userPreferenceRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("用戶偏好設定不存在"));
        
        // 獲取已存在的推薦（不使用額度）
        List<User> candidates = recommendationEngine.getCandidates(user, preferences);
        
        // 記錄這些用戶已被顯示（首次載入也要記錄）
        if (!candidates.isEmpty()) {
            recordDisplayedUsers(userId, candidates);
        }
        
        return candidates.stream()
            .map(this::convertToCandidateResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * @brief 記錄已顯示的用戶
     * @param viewerId 查看者用戶ID
     * @param displayedUsers 已顯示的用戶列表
     */
    private void recordDisplayedUsers(Long viewerId, List<User> displayedUsers) {
        try {
            for (User user : displayedUsers) {
                // 檢查是否已記錄，避免重複插入
                if (!userDisplayRecordRepository.hasDisplayedToday(viewerId, user.getId())) {
                    com.example.demo.model.entity.UserDisplayRecord record = 
                        new com.example.demo.model.entity.UserDisplayRecord(viewerId, user.getId());
                    userDisplayRecordRepository.save(record);
                }
            }
        } catch (Exception e) {
            // 記錄顯示用戶失敗不影響主流程
            System.err.println("記錄顯示用戶失敗: " + e.getMessage());
        }
    }
    
    /**
     * @brief 獲取用戶剩餘額度資訊
     * @param userId 用戶ID
     * @return 額度資訊Map
     */
    public java.util.Map<String, Object> getQuotaInfo(Long userId) {
        java.util.Map<String, Object> quotaInfo = new java.util.HashMap<>();
        
        var quota = quotaService.getTodayQuota(userId);
        quotaInfo.put("remainingQuota", quota.getRemainingQuota());
        quotaInfo.put("usedQuota", quota.getUsedQuota());
        quotaInfo.put("initialQuota", quota.getInitialQuota());
        quotaInfo.put("hasEnoughForRecommendation", quota.getRemainingQuota() >= 10);
        
        return quotaInfo;
    }
    
    /**
     * @brief 處理滑動操作
     * @param swiperId 執行滑動操作的用戶ID
     * @param request 滑動請求資料
     * @return 滑動操作結果回應
     * @throws RuntimeException 當用戶不存在或已經對目標用戶操作過時
     * 
     * 驗證用戶存在性和重複操作，保存滑動記錄，檢查是否相互喜歡，
     * 如果是則創建配對記錄。使用交易管理確保資料一致性。
     */
    @Transactional
    public SwipeResponse processSwipe(Long swiperId, SwipeRequest request) {
        User swiper = userRepository.findById(swiperId)
            .orElseThrow(() -> new RuntimeException("滑動用戶不存在"));
        
        User swiped = userRepository.findById(request.getTargetUserId())
            .orElseThrow(() -> new RuntimeException("目標用戶不存在"));
        
        if (swipeRecordRepository.findBySwiperAndSwiped(swiper, swiped).isPresent()) {
            throw new RuntimeException("已經對此用戶進行過操作");
        }
        
        SwipeRecord swipeRecord = new SwipeRecord(swiper, swiped, request.getIsLike());
        swipeRecordRepository.save(swipeRecord);
        
        if (request.getIsLike()) {
            Optional<SwipeRecord> reciprocalSwipe = swipeRecordRepository
                .findMutualLike(request.getTargetUserId(), swiperId);
            
            if (reciprocalSwipe.isPresent()) {
                MatchRecord matchRecord = createMatch(swiper, swiped);
                MatchResponse matchResponse = convertToMatchResponse(matchRecord, swiper);
                return new SwipeResponse(true, matchResponse, "配對成功！");
            }
        }
        
        return new SwipeResponse(false, "操作完成");
    }
    
    /**
     * @brief 創建配對記錄
     * @param user1 配對中的一個用戶
     * @param user2 配對中的另一個用戶
     * @return 創建的配對記錄
     * 
     * 當雙方互相喜歡時調用，創建新的配對記錄並儲存到資料庫。
     */
    @Transactional
    public MatchRecord createMatch(User user1, User user2) {
        MatchRecord matchRecord = new MatchRecord(user1, user2);
        return matchRecordRepository.save(matchRecord);
    }
    
    /**
     * @brief 獲取用戶的所有配對記錄
     * @param userId 用戶的唯一識別碼
     * @return 配對資訊回應列表
     * 
     * 查詢用戶的所有有效配對記錄，並轉換為回應格式。
     */
    public List<MatchResponse> getUserMatches(Long userId) {
        List<MatchRecord> matches = matchRecordRepository.findActiveMatchesByUserId(userId);
        
        return matches.stream()
            .map(match -> convertToMatchResponse(match, userRepository.findById(userId).orElse(null)))
            .collect(Collectors.toList());
    }
    
    /**
     * @brief 將用戶實體轉換為候選人回應物件
     * @param user 用戶實體
     * @return 候選人資訊回應物件
     * 
     * 將用戶實體的資料轉換為適合前端顯示的候選人格式。
     */
    private CandidateResponse convertToCandidateResponse(User user) {
        return new CandidateResponse(
            user.getId(),
            user.getName(),
            user.getAge(),
            user.getGender().getValue(),
            user.getBio(),
            user.getPhotoUrl(),
            user.getCompatibilityScore()
        );
    }
    
    /**
     * @brief 將配對記錄轉換為配對回應物件
     * @param matchRecord 配對記錄實體
     * @param currentUser 當前用戶
     * @return 配對資訊回應物件
     * 
     * 將配對記錄轉換為適合前端顯示的格式，包含配對對方的資訊。
     */
    private MatchResponse convertToMatchResponse(MatchRecord matchRecord, User currentUser) {
        User matchedUser = matchRecord.getUser1().getId().equals(currentUser.getId()) ? 
                          matchRecord.getUser2() : matchRecord.getUser1();
        
        UserResponse matchedUserResponse = UserResponse.fromUser(matchedUser);
        
        return new MatchResponse(
            matchRecord.getId(),
            matchedUserResponse,
            matchRecord.getMatchedAt(),
            matchRecord.getIsActive()
        );
    }
}