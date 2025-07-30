package com.example.demo.model.repository;

import com.example.demo.model.entity.UserDailyQuota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

/**
 * @file UserDailyQuotaRepository.java
 * @brief 用戶每日額度資料存取介面
 * 
 * 提供用戶每日額度的資料庫操作方法，包含查詢、更新和清理功能。
 */
@Repository
public interface UserDailyQuotaRepository extends JpaRepository<UserDailyQuota, Long> {
    
    /**
     * @brief 根據用戶ID和日期查找額度記錄
     * @param userId 用戶ID
     * @param quotaDate 額度日期
     * @return 額度記錄（可能為空）
     */
    Optional<UserDailyQuota> findByUserIdAndQuotaDate(Long userId, LocalDate quotaDate);
    
    /**
     * @brief 根據用戶ID查找今日額度記錄
     * @param userId 用戶ID
     * @return 今日額度記錄（可能為空）
     */
    @Query("SELECT udq FROM UserDailyQuota udq WHERE udq.userId = :userId AND udq.quotaDate = CURRENT_DATE")
    Optional<UserDailyQuota> findTodayQuotaByUserId(@Param("userId") Long userId);
    
    /**
     * @brief 檢查用戶今日是否有額度記錄
     * @param userId 用戶ID
     * @return 是否存在今日額度記錄
     */
    @Query("SELECT COUNT(udq) > 0 FROM UserDailyQuota udq WHERE udq.userId = :userId AND udq.quotaDate = CURRENT_DATE")
    boolean existsTodayQuotaByUserId(@Param("userId") Long userId);
    
    /**
     * @brief 清理過期的額度記錄（保留最近30天）
     * @param cutoffDate 清理的截止日期
     * @return 刪除的記錄數量
     */
    @Modifying
    @Query("DELETE FROM UserDailyQuota udq WHERE udq.quotaDate < :cutoffDate")
    int deleteByQuotaDateBefore(@Param("cutoffDate") LocalDate cutoffDate);
    
    /**
     * @brief 統計指定日期的總使用額度
     * @param quotaDate 日期
     * @return 總使用額度
     */
    @Query("SELECT COALESCE(SUM(udq.usedQuota), 0) FROM UserDailyQuota udq WHERE udq.quotaDate = :quotaDate")
    Long getTotalUsedQuotaByDate(@Param("quotaDate") LocalDate quotaDate);
    
    /**
     * @brief 統計指定用戶的總使用額度
     * @param userId 用戶ID
     * @return 總使用額度
     */
    @Query("SELECT COALESCE(SUM(udq.usedQuota), 0) FROM UserDailyQuota udq WHERE udq.userId = :userId")
    Long getTotalUsedQuotaByUserId(@Param("userId") Long userId);
    
    /**
     * @brief 查找指定日期範圍內有額度記錄的所有用戶
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 用戶ID列表
     */
    @Query("SELECT DISTINCT udq.userId FROM UserDailyQuota udq WHERE udq.quotaDate BETWEEN :startDate AND :endDate")
    java.util.List<Long> findUserIdsWithQuotaBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}