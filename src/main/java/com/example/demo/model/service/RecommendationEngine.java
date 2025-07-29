package com.example.demo.model.service;

import com.example.demo.model.entity.User;
import com.example.demo.model.entity.UserPreference;
import com.example.demo.model.entity.UserInterest;
import com.example.demo.model.repository.UserRepository;
import com.example.demo.model.repository.SwipeRecordRepository;
import com.example.demo.model.repository.MatchRecordRepository;
import com.example.demo.model.repository.UserInterestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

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
     * @brief 用戶興趣資料存取層
     */
    @Autowired
    private UserInterestRepository userInterestRepository;
    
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
     * - 年齡差異（權重 25%）
     * - 個人簡介完整性（權重 15%）
     * - 興趣匹配度（權重 15%）
     * - 照片存在性（權重 10%）
     * - 活躍度指標（權重 15%）
     * - 隨機因子（權重 20%）
     */
    public double calculateCompatibility(User user1, User user2) {
        double score = 0.0;
        
        // 年齡差異計算（權重 25%）
        int ageDiff = Math.abs(user1.getAge() - user2.getAge());
        double ageScore = Math.max(0, 1.0 - (ageDiff / 20.0));
        score += ageScore * 0.25;
        
        // 個人簡介完整性（權重 15%）
        if (user1.getBio() != null && user2.getBio() != null && 
            user1.getBio().length() > 0 && user2.getBio().length() > 0) {
            score += 0.15;
        }
        
        // 興趣匹配度計算（權重 15%）
        double interestScore = calculateInterestMatch(user1.getId(), user2.getId());
        score += interestScore * 0.15;
        
        // 照片存在性（權重 10%）
        if (user2.getPhotoUrl() != null && !user2.getPhotoUrl().isEmpty()) {
            score += 0.1;
        }
        
        // 活躍度指標（權重 15%）
        double activityScore = calculateActivityScore(user2);
        score += activityScore * 0.15;
        
        // 隨機因子（權重 20%）
        score += Math.random() * 0.20;
        
        return Math.round(score * 100.0) / 100.0;
    }
    
    /**
     * @brief 計算兩個用戶之間的興趣匹配度
     * @param userId1 第一個用戶ID
     * @param userId2 第二個用戶ID
     * @return 興趣匹配分數，範圍 0.0-1.0
     * 
     * 計算兩個用戶興趣標籤的重疊程度，重疊越多分數越高。
     * 如果任一用戶沒有興趣標籤，則返回 0.0。
     */
    private double calculateInterestMatch(Long userId1, Long userId2) {
        List<String> interests1 = userInterestRepository.findInterestNamesByUserId(userId1);
        List<String> interests2 = userInterestRepository.findInterestNamesByUserId(userId2);
        
        // 如果任一用戶沒有興趣標籤，返回 0.0
        if (interests1.isEmpty() || interests2.isEmpty()) {
            return 0.0;
        }
        
        // 計算興趣重疊數量
        long commonInterests = interests1.stream()
            .filter(interests2::contains)
            .count();
        
        // 計算興趣匹配分數：重疊數量 / 較少興趣的用戶的興趣總數
        int minInterestCount = Math.min(interests1.size(), interests2.size());
        if (minInterestCount == 0) {
            return 0.0;
        }
        
        return (double) commonInterests / minInterestCount;
    }
    
    /**
     * @brief 計算用戶活躍度分數
     * @param user 要計算活躍度的用戶
     * @return 活躍度分數，範圍 0.0-1.0
     * 
     * 根據用戶最近登入時間計算活躍度分數：
     * - 1天內登入：1.0
     * - 1-3天：0.8
     * - 3-7天：0.6
     * - 7-14天：0.4
     * - 14-30天：0.2
     * - 30天以上或從未登入：0.0
     */
    private double calculateActivityScore(User user) {
        LocalDateTime lastLogin = user.getLastLoginAt();
        
        // 如果從未登入，返回0分
        if (lastLogin == null) {
            return 0.0;
        }
        
        LocalDateTime now = LocalDateTime.now();
        long daysSinceLogin = ChronoUnit.DAYS.between(lastLogin, now);
        
        if (daysSinceLogin <= 1) {
            return 1.0;  // 1天內登入
        } else if (daysSinceLogin <= 3) {
            return 0.8;  // 1-3天
        } else if (daysSinceLogin <= 7) {
            return 0.6;  // 3-7天
        } else if (daysSinceLogin <= 14) {
            return 0.4;  // 7-14天
        } else if (daysSinceLogin <= 30) {
            return 0.2;  // 14-30天
        } else {
            return 0.0;  // 30天以上
        }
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