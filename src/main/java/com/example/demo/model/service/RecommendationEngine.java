package com.example.demo.model.service;

import com.example.demo.model.entity.User;
import com.example.demo.model.entity.UserPreference;
import com.example.demo.model.repository.UserRepository;
import com.example.demo.model.repository.SwipeRecordRepository;
import com.example.demo.model.repository.MatchRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Comparator;

/**
 * @file RecommendationEngine.java
 * @brief 推薦引擎服務類別
 * 
 * 負責配對系統中的用戶推薦算法，包含候選人篩選、相容性計算和排序功能。
 * 根據用戶偏好、滑動歷史和配對記錄進行智能推薦。
 */
@Service
public class RecommendationEngine {
    
    /**
     * @brief 用戶資料存取層
     */
    @Autowired
    private UserRepository userRepository;
    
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
     * @brief 根據用戶偏好獲取候選人列表
     * @param targetUser 目標用戶
     * @param preferences 用戶偏好設定
     * @return 符合條件的候選人列表，按相容性分數排序
     * 
     * 根據用戶的年齡、性別偏好進行篩選，排除已滑動過的用戶，
     * 並通過推薦算法進行相容性計算和排序。
     */
    public List<User> getCandidates(User targetUser, UserPreference preferences) {
        List<Long> excludedIds = swipeRecordRepository.findSwipedUserIdsBySwiperId(targetUser.getId());
        excludedIds.add(targetUser.getId());
        
        User.Gender preferredGender = mapPreferredGenderToUserGender(preferences.getPreferredGender());
        
        List<User> candidates;
        if (preferredGender != null) {
            candidates = userRepository.findCandidatesByPreferences(
                preferences.getMinAge(),
                preferences.getMaxAge(),
                preferredGender,
                excludedIds
            );
        } else {
            candidates = userRepository.findCandidatesByPreferencesAllGenders(
                preferences.getMinAge(),
                preferences.getMaxAge(),
                excludedIds
            );
        }
        
        return getTopMatches(targetUser, candidates, 8);
    }
    
    /**
     * @brief 獲取最佳配對候選人
     * @param targetUser 目標用戶
     * @param candidates 候選人列表
     * @param limit 返回的最大數量
     * @return 按相容性分數排序的最佳候選人列表
     * 
     * 對所有候選人計算相容性分數，按分數由高到低排序，
     * 返回指定數量的最佳候選人。
     */
    public List<User> getTopMatches(User targetUser, List<User> candidates, int limit) {
        return candidates.stream()
            .map(candidate -> {
                double score = calculateCompatibility(targetUser, candidate);
                candidate.setCompatibilityScore(score);
                return candidate;
            })
            .sorted(Comparator.comparing(User::getCompatibilityScore).reversed())
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    /**
     * @brief 計算兩個用戶之間的相容性分數
     * @param user1 第一個用戶
     * @param user2 第二個用戶
     * @return 相容性分數，範圍 0.0-1.0
     * 
     * 綜合考慮多個因素計算相容性：
     * - 年齡差異（權重 30%）
     * - 個人簡介完整性（權重 20%）
     * - 照片存在性（權重 10%）
     * - 隨機因子（權重 40%）
     */
    public double calculateCompatibility(User user1, User user2) {
        double score = 0.0;
        
        int ageDiff = Math.abs(user1.getAge() - user2.getAge());
        double ageScore = Math.max(0, 1.0 - (ageDiff / 20.0));
        score += ageScore * 0.3;
        
        if (user1.getBio() != null && user2.getBio() != null && 
            user1.getBio().length() > 0 && user2.getBio().length() > 0) {
            score += 0.2;
        }
        
        if (user2.getPhotoUrl() != null && !user2.getPhotoUrl().isEmpty()) {
            score += 0.1;
        }
        
        score += Math.random() * 0.4;
        
        return Math.round(score * 100.0) / 100.0;
    }
    
    /**
     * @brief 將用戶偏好性別對應到用戶實體性別
     * @param preferredGender 用戶偏好的性別類型
     * @return 對應的用戶性別，如果是 BOTH 則返回 null
     * 
     * 將偏好設定中的性別類型轉換為用戶實體中的性別類型，
     * 用於資料庫查詢的條件篩選。
     */
    private User.Gender mapPreferredGenderToUserGender(UserPreference.PreferredGender preferredGender) {
        if (preferredGender == null || preferredGender == UserPreference.PreferredGender.BOTH) {
            return null;
        }
        return preferredGender == UserPreference.PreferredGender.MALE ? 
               User.Gender.MALE : User.Gender.FEMALE;
    }
}