package com.example.demo.model.repository;

import com.example.demo.model.entity.SwipeRecord;
import com.example.demo.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @file SwipeRecordRepository.java
 * @brief 滑動記錄資料存取層接口
 * 
 * 繼承 JpaRepository 提供基本的 CRUD 操作，並定義額外的查詢方法。
 * 包含用戶滑動記錄查詢、配額統計和相互喜歡檢查等功能。
 */
@Repository
public interface SwipeRecordRepository extends JpaRepository<SwipeRecord, Long> {
    
    /**
     * @brief 根據滑動者和被滑動者查找記錄
     * @param swiper 執行滑動操作的用戶
     * @param swiped 被滑動的目標用戶
     * @return 包裝在 Optional 中的滑動記錄，如果找不到則為空
     * 
     * 用於檢查特定用戶對是否已對某個目標用戶進行過滑動操作。
     */
    Optional<SwipeRecord> findBySwiperAndSwiped(User swiper, User swiped);
    
    /**
     * @brief 根據滑動者ID查找所有記錄
     * @param swiperId 滑動者的用戶ID
     * @return 該用戶的所有滑動記錄列表
     * 
     * 獲取特定用戶的所有滑動操作歷史記錄。
     */
    List<SwipeRecord> findBySwiperId(Long swiperId);
    
    /**
     * @brief 根據滑動者ID和喜歡狀態查找記錄
     * @param swiperId 滑動者的用戶ID
     * @param isLike 滑動操作類型（true=喜歡，false=拒絕）
     * @return 符合條件的滑動記錄列表
     * 
     * 獲取特定用戶的特定類型滑動記錄，例如只查看喜歡的記錄。
     */
    List<SwipeRecord> findBySwiperIdAndIsLike(Long swiperId, Boolean isLike);
    
    /**
     * @brief 根據滑動者ID查找所有被滑動用戶的ID
     * @param swiperId 滑動者的用戶ID
     * @return 被該用戶滑動過的所有用戶ID列表
     * 
     * 用於在推薦算法中排除已經滑動過的用戶，避免重複推薦。
     */
    @Query("SELECT sr.swiped.id FROM SwipeRecord sr WHERE sr.swiper.id = :swiperId")
    List<Long> findSwipedUserIdsBySwiperId(@Param("swiperId") Long swiperId);
    
    /**
     * @brief 統計特定時間後的滑動次數
     * @param swiperId 滑動者的用戶ID
     * @param startDate 開始時間
     * @return 指定時間後的滑動次數
     * 
     * 用於檢查用戶的每日滑動配額，防止過度使用。
     */
    @Query("SELECT COUNT(sr) FROM SwipeRecord sr WHERE sr.swiper.id = :swiperId AND sr.createdAt >= :startDate")
    long countBySwiperidAndCreatedAtAfter(@Param("swiperId") Long swiperId, @Param("startDate") LocalDateTime startDate);
    
    /**
     * @brief 查找相互喜歡的記錄
     * @param user1Id 第一個用戶的ID
     * @param user2Id 第二個用戶的ID
     * @return 包裝在 Optional 中的喜歡記錄，如果找不到則為空
     * 
     * 用於檢查是否存在相互喜歡的情況，以此判斷是否可以配對成功。
     */
    @Query("SELECT sr FROM SwipeRecord sr WHERE sr.swiper.id = :user1Id AND sr.swiped.id = :user2Id AND sr.isLike = true")
    Optional<SwipeRecord> findMutualLike(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);
}