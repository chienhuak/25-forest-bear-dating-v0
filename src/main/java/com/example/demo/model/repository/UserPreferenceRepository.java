package com.example.demo.model.repository;

import com.example.demo.model.entity.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @file UserPreferenceRepository.java
 * @brief 用戶偏好設定資料存取層接口
 * 
 * 繼承 JpaRepository 提供基本的 CRUD 操作，並定義額外的查詢方法。
 * 由於 UserPreference 與 User 為一對一關係，主要通過用戶 ID 進行操作。
 */
@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {
    
    /**
     * @brief 根據用戶 ID 查找偏好設定
     * @param userId 用戶的唯一識別碼
     * @return 包裝在 Optional 中的用戶偏好設定，如果找不到則為空
     * 
     * 由於一對一關係，每個用戶最多只有一筆偏好設定。
     */
    Optional<UserPreference> findByUserId(Long userId);
    
    /**
     * @brief 根據用戶 ID 刪除偏好設定
     * @param userId 要刪除偏好設定的用戶 ID
     * 
     * 用於用戶帳號刪除或重設偏好設定時使用。
     * 由於一對一關係，最多只會刪除一筆資料。
     */
    void deleteByUserId(Long userId);
}