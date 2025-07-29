package com.example.demo.model.repository;

import com.example.demo.model.entity.UserInterest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @file UserInterestRepository.java
 * @brief 用戶興趣資料存取層
 * 
 * 提供用戶興趣相關的資料庫操作，包含查詢用戶興趣、
 * 根據用戶ID獲取興趣列表等功能。
 */
@Repository
public interface UserInterestRepository extends JpaRepository<UserInterest, Long> {
    
    /**
     * @brief 根據用戶ID查詢所有興趣
     * @param userId 用戶ID
     * @return 該用戶的所有興趣列表
     */
    List<UserInterest> findByUserId(Long userId);
    
    /**
     * @brief 根據用戶ID查詢興趣名稱列表
     * @param userId 用戶ID
     * @return 該用戶的興趣名稱列表
     */
    @Query("SELECT ui.interestName FROM UserInterest ui WHERE ui.userId = :userId")
    List<String> findInterestNamesByUserId(@Param("userId") Long userId);
    
    /**
     * @brief 根據用戶ID刪除所有興趣
     * @param userId 用戶ID
     */
    void deleteByUserId(Long userId);
    
    /**
     * @brief 根據用戶ID和興趣名稱查詢是否存在
     * @param userId 用戶ID
     * @param interestName 興趣名稱
     * @return 是否存在該興趣
     */
    boolean existsByUserIdAndInterestName(Long userId, String interestName);
} 