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
     * @brief 每日滑動配額限制
     */
    private static final int DAILY_SWIPE_LIMIT = 20;
    
    /**
     * @brief 檢查用戶是否還有今日滑動配額
     * @param userId 用戶的唯一識別碼
     * @return true 如果還有配額，false 如果已用完
     * 
     * 計算用戶在當日的滑動次數，與每日配額限制進行比較。
     */
    public boolean hasQuota(Long userId) {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        long todaySwipeCount = swipeRecordRepository.countBySwiperidAndCreatedAtAfter(userId, startOfDay);
        return todaySwipeCount < DAILY_SWIPE_LIMIT;
    }
    
    /**
     * @brief 獲取推薦候選人列表
     * @param userId 用戶的唯一識別碼
     * @return 候選人資訊回應列表
     * @throws RuntimeException 當配額不足、用戶不存在或偏好設定不存在時
     * 
     * 檢查配額狀態，獲取用戶偏好，調用推薦引擎獲取候選人，
     * 並轉換為回應格式。
     */
    public List<CandidateResponse> getCandidates(Long userId) {
        if (!hasQuota(userId)) {
            throw new RuntimeException("今日配對額度已用完");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用戶不存在"));
            
        UserPreference preferences = userPreferenceRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("用戶偏好設定不存在"));
        
        List<User> candidates = recommendationEngine.getCandidates(user, preferences);
        
        return candidates.stream()
            .map(this::convertToCandidateResponse)
            .collect(Collectors.toList());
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
        
        UserResponse matchedUserResponse = new UserResponse(
            matchedUser.getId(),
            matchedUser.getUsername(),
            matchedUser.getName(),
            matchedUser.getAge(),
            matchedUser.getGender().getValue(),
            matchedUser.getBio(),
            matchedUser.getPhotoUrl()
        );
        
        return new MatchResponse(
            matchRecord.getId(),
            matchedUserResponse,
            matchRecord.getMatchedAt(),
            matchRecord.getIsActive()
        );
    }
}