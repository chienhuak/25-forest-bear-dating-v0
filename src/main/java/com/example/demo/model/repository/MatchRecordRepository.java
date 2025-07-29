package com.example.demo.model.repository;

import com.example.demo.model.entity.MatchRecord;
import com.example.demo.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @file MatchRecordRepository.java
 * @brief 配對記錄資料存取層接口
 * 
 * 繼承 JpaRepository 提供基本的 CRUD 操作，並定義額外的查詢方法。
 * 包含用戶配對關係查詢、有效配對統計和配對用戶列表等功能。
 */
@Repository
public interface MatchRecordRepository extends JpaRepository<MatchRecord, Long> {
    
    /**
     * @brief 根據用戶ID查找所有有效配對記錄
     * @param userId 用戶的唯一識別碼
     * @return 該用戶的所有有效配對記錄列表
     * 
     * 查找指定用戶作為 user1 或 user2 的所有有效配對記錄。
     */
    @Query("SELECT mr FROM MatchRecord mr WHERE (mr.user1.id = :userId OR mr.user2.id = :userId) AND mr.isActive = true")
    List<MatchRecord> findActiveMatchesByUserId(@Param("userId") Long userId);
    
    /**
     * @brief 根據兩個用戶ID查找配對記錄
     * @param user1Id 第一個用戶的ID
     * @param user2Id 第二個用戶的ID
     * @return 包裝在 Optional 中的配對記錄，如果找不到則為空
     * 
     * 無論參數順序，查找兩個用戶之間的配對記錄。
     */
    @Query("SELECT mr FROM MatchRecord mr WHERE ((mr.user1.id = :user1Id AND mr.user2.id = :user2Id) OR (mr.user1.id = :user2Id AND mr.user2.id = :user1Id))")
    Optional<MatchRecord> findByUsers(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);
    
    /**
     * @brief 根據用戶ID查找所有配對的用戶
     * @param userId 用戶的唯一識別碼
     * @return 與該用戶配對的所有用戶列表
     * 
     * 使用 CASE 語句選擇配對中的另一方用戶，只返回有效配對。
     */
    @Query("SELECT CASE WHEN mr.user1.id = :userId THEN mr.user2 ELSE mr.user1 END FROM MatchRecord mr WHERE (mr.user1.id = :userId OR mr.user2.id = :userId) AND mr.isActive = true")
    List<User> findMatchedUsersByUserId(@Param("userId") Long userId);
    
    /**
     * @brief 統計用戶的有效配對數量
     * @param userId 用戶的唯一識別碼
     * @return 該用戶的有效配對數量
     * 
     * 用於統計用戶的配對成功數量，可用於數據分析或限制檢查。
     */
    @Query("SELECT COUNT(mr) FROM MatchRecord mr WHERE (mr.user1.id = :userId OR mr.user2.id = :userId) AND mr.isActive = true")
    long countActiveMatchesByUserId(@Param("userId") Long userId);
}