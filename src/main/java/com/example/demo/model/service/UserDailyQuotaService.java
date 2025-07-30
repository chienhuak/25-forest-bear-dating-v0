package com.example.demo.model.service;

import com.example.demo.model.entity.UserDailyQuota;
import com.example.demo.model.repository.UserDailyQuotaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

/**
 * @file UserDailyQuotaService.java
 * @brief 用戶每日額度服務層類別
 * 
 * 提供用戶每日額度相關的業務邏輯處理，包含額度查詢、使用、重置等功能。
 * 確保額度系統的安全性和一致性，防止客戶端篡改。
 */
@Service
public class UserDailyQuotaService {
    
    @Autowired
    private UserDailyQuotaRepository userDailyQuotaRepository;
    
    /**
     * @brief 每日額度常數
     */
    private static final Integer DAILY_INITIAL_QUOTA = 20;
    private static final Integer USE_QUOTA_AMOUNT = 10;
    
    /**
     * @brief 獲取用戶今日額度資訊
     * @param userId 用戶ID
     * @return 今日額度記錄
     */
    @Transactional
    public UserDailyQuota getTodayQuota(Long userId) {
        Optional<UserDailyQuota> quotaOpt = userDailyQuotaRepository.findTodayQuotaByUserId(userId);
        
        if (quotaOpt.isPresent()) {
            return quotaOpt.get();
        } else {
            // 如果今日沒有額度記錄，創建新的記錄
            UserDailyQuota newQuota = new UserDailyQuota(userId, LocalDate.now());
            newQuota.setInitialQuota(DAILY_INITIAL_QUOTA);
            newQuota.setUsedQuota(0);
            newQuota.setRemainingQuota(DAILY_INITIAL_QUOTA);
            return userDailyQuotaRepository.save(newQuota);
        }
    }
    
    /**
     * @brief 檢查用戶是否有足夠額度
     * @param userId 用戶ID
     * @param amount 需要的額度數量
     * @return 是否有足夠額度
     */
    public boolean hasEnoughQuota(Long userId, Integer amount) {
        UserDailyQuota quota = getTodayQuota(userId);
        return quota.hasEnoughQuota(amount);
    }
    
    /**
     * @brief 使用額度（預設使用10點）
     * @param userId 用戶ID
     * @return 使用後的額度記錄，如果額度不足則返回null
     */
    @Transactional
    public UserDailyQuota useQuota(Long userId) {
        return useQuota(userId, USE_QUOTA_AMOUNT);
    }
    
    /**
     * @brief 使用指定數量的額度
     * @param userId 用戶ID
     * @param amount 要使用的額度數量
     * @return 使用後的額度記錄，如果額度不足則返回null
     */
    @Transactional
    public UserDailyQuota useQuota(Long userId, Integer amount) {
        UserDailyQuota quota = getTodayQuota(userId);
        
        if (!quota.useQuota(amount)) {
            // 額度不足
            return null;
        }
        
        return userDailyQuotaRepository.save(quota);
    }
    
    /**
     * @brief 獲取用戶剩餘額度
     * @param userId 用戶ID
     * @return 剩餘額度數量
     */
    public Integer getRemainingQuota(Long userId) {
        UserDailyQuota quota = getTodayQuota(userId);
        return quota.getRemainingQuota();
    }
    
    /**
     * @brief 獲取用戶已使用額度
     * @param userId 用戶ID
     * @return 已使用額度數量
     */
    public Integer getUsedQuota(Long userId) {
        UserDailyQuota quota = getTodayQuota(userId);
        return quota.getUsedQuota();
    }
    
    /**
     * @brief 重置指定用戶的今日額度（管理員功能）
     * @param userId 用戶ID
     * @return 重置後的額度記錄
     */
    @Transactional
    public UserDailyQuota resetTodayQuota(Long userId) {
        UserDailyQuota quota = getTodayQuota(userId);
        quota.resetDailyQuota();
        return userDailyQuotaRepository.save(quota);
    }
    
    /**
     * @brief 清理過期的額度記錄（每天凌晨執行）
     * 保留最近30天的資料，清理更早的記錄以節省存儲空間
     */
    @Scheduled(cron = "0 0 1 * * ?") // 每天凌晨1點執行
    @Transactional
    public void cleanupExpiredQuotaRecords() {
        LocalDate cutoffDate = LocalDate.now().minusDays(30);
        int deletedCount = userDailyQuotaRepository.deleteByQuotaDateBefore(cutoffDate);
        System.out.println("清理過期額度記錄：刪除了 " + deletedCount + " 條記錄");
    }
    
    /**
     * @brief 獲取系統統計資訊
     * @return 包含今日總使用額度等統計資訊的Map
     */
    public java.util.Map<String, Object> getQuotaStatistics() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        LocalDate today = LocalDate.now();
        Long todayTotalUsed = userDailyQuotaRepository.getTotalUsedQuotaByDate(today);
        
        stats.put("todayTotalUsedQuota", todayTotalUsed);
        stats.put("dailyInitialQuota", DAILY_INITIAL_QUOTA);
        stats.put("useQuotaAmount", USE_QUOTA_AMOUNT);
        stats.put("currentDate", today);
        
        return stats;
    }
    
    /**
     * @brief 獲取用戶歷史額度使用總量
     * @param userId 用戶ID
     * @return 歷史總使用額度
     */
    public Long getUserTotalUsedQuota(Long userId) {
        return userDailyQuotaRepository.getTotalUsedQuotaByUserId(userId);
    }
    
    /**
     * @brief 檢查用戶今日是否已經使用過額度
     * @param userId 用戶ID
     * @return 是否已使用過額度
     */
    public boolean hasUsedQuotaToday(Long userId) {
        UserDailyQuota quota = getTodayQuota(userId);
        return quota.getUsedQuota() > 0;
    }
}