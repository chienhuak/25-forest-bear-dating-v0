package com.example.demo.model.repository;

import com.example.demo.model.entity.UserDisplayRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * @file UserDisplayRecordRepository.java
 * @brief 用戶顯示記錄資料存取介面
 * 
 * 提供用戶顯示記錄的資料庫操作方法，用於追蹤已顯示的用戶避免重複推薦。
 */
@Repository
public interface UserDisplayRecordRepository extends JpaRepository<UserDisplayRecord, Long> {
    
    /**
     * @brief 查找指定用戶今日已顯示的用戶ID列表
     * @param viewerId 查看者用戶ID
     * @return 已顯示的用戶ID列表
     */
    @Query("SELECT udr.displayedUserId FROM UserDisplayRecord udr WHERE udr.viewerId = :viewerId AND udr.displayDate = CURRENT_DATE")
    List<Long> findTodayDisplayedUserIds(@Param("viewerId") Long viewerId);
    
    /**
     * @brief 查找指定用戶在指定日期已顯示的用戶ID列表
     * @param viewerId 查看者用戶ID
     * @param displayDate 顯示日期
     * @return 已顯示的用戶ID列表
     */
    @Query("SELECT udr.displayedUserId FROM UserDisplayRecord udr WHERE udr.viewerId = :viewerId AND udr.displayDate = :displayDate")
    List<Long> findDisplayedUserIdsByDate(@Param("viewerId") Long viewerId, @Param("displayDate") LocalDate displayDate);
    
    /**
     * @brief 檢查指定用戶今日是否已顯示過某個用戶
     * @param viewerId 查看者用戶ID
     * @param displayedUserId 被顯示的用戶ID
     * @return 是否已顯示過
     */
    @Query("SELECT COUNT(udr) > 0 FROM UserDisplayRecord udr WHERE udr.viewerId = :viewerId AND udr.displayedUserId = :displayedUserId AND udr.displayDate = CURRENT_DATE")
    boolean hasDisplayedToday(@Param("viewerId") Long viewerId, @Param("displayedUserId") Long displayedUserId);
    
    /**
     * @brief 批量插入顯示記錄
     * @param viewerId 查看者用戶ID
     * @param displayedUserIds 被顯示的用戶ID列表
     * @param displayDate 顯示日期
     */
    @Modifying
    @Query(value = "INSERT INTO user_display_record (viewer_id, displayed_user_id, display_date, created_at) " +
                   "SELECT :viewerId, user_id, :displayDate, NOW() FROM " +
                   "(SELECT UNNEST(CAST(:displayedUserIds AS BIGINT[])) AS user_id) AS temp " +
                   "ON CONFLICT (viewer_id, displayed_user_id, display_date) DO NOTHING", 
           nativeQuery = true)
    void batchInsertDisplayRecords(@Param("viewerId") Long viewerId, 
                                   @Param("displayedUserIds") Long[] displayedUserIds, 
                                   @Param("displayDate") LocalDate displayDate);
    
    /**
     * @brief 清理過期的顯示記錄（保留最近7天）
     * @param cutoffDate 清理的截止日期
     * @return 刪除的記錄數量
     */
    @Modifying
    @Query("DELETE FROM UserDisplayRecord udr WHERE udr.displayDate < :cutoffDate")
    int deleteByDisplayDateBefore(@Param("cutoffDate") LocalDate cutoffDate);
    
    /**
     * @brief 統計指定用戶今日已顯示的用戶數量
     * @param viewerId 查看者用戶ID
     * @return 已顯示的用戶數量
     */
    @Query("SELECT COUNT(udr) FROM UserDisplayRecord udr WHERE udr.viewerId = :viewerId AND udr.displayDate = CURRENT_DATE")
    long countTodayDisplayedUsers(@Param("viewerId") Long viewerId);
    
    /**
     * @brief 查找指定用戶在指定日期範圍內的顯示記錄
     * @param viewerId 查看者用戶ID
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 顯示記錄列表
     */
    @Query("SELECT udr FROM UserDisplayRecord udr WHERE udr.viewerId = :viewerId AND udr.displayDate BETWEEN :startDate AND :endDate ORDER BY udr.createdAt DESC")
    List<UserDisplayRecord> findByViewerIdAndDateRange(@Param("viewerId") Long viewerId, 
                                                        @Param("startDate") LocalDate startDate, 
                                                        @Param("endDate") LocalDate endDate);
}