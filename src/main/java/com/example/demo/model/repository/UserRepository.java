package com.example.demo.model.repository;

import com.example.demo.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @file UserRepository.java
 * @brief 用戶資料存取層接口
 * 
 * 繼承 JpaRepository 提供基本的 CRUD 操作，並定義額外的查詢方法。
 * 包含用戲名查詢、存在性檢查和登入驗證等功能。
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * @brief 根據用戶名查找用戶
     * @param username 要查詢的用戶名
     * @return 包裝在 Optional 中的用戶對象，如果找不到則為空
     * 
     * 使用 Spring Data JPA 的命名約定查詢方法。
     */
    Optional<User> findByUsername(String username);
    
    /**
     * @brief 檢查用戶名是否已存在
     * @param username 要檢查的用戶名
     * @return true 如果用戶名已存在，false 否則
     * 
     * 高效的存在性檢查，不需要加載完整的實體數據。
     */
    boolean existsByUsername(String username);
    
    /**
     * @brief 根據用戶名和密碼查找用戶（用於登入驗證）
     * @param username 用戶名
     * @param password 密碼
     * @return 包裝在 Optional 中的用戶對象，如果登入資訊不符合則為空
     * 
     * 使用 JPQL 查詢驗證用戶登入資訊。注意：實際應用中應使用加密密碼。
     */
    @Query("SELECT u FROM User u WHERE u.username = :username AND u.password = :password")
    Optional<User> findByUsernameAndPassword(@Param("username") String username, @Param("password") String password);
    
    /**
     * @brief 根據偏好設定查詢候選用戶（指定性別）
     * @param minAge 最小年齡
     * @param maxAge 最大年齡  
     * @param gender 性別偏好
     * @param excludedIds 要排除的用戶ID列表
     * @return 符合條件的用戶列表
     */
    @Query("SELECT u FROM User u WHERE u.age BETWEEN :minAge AND :maxAge AND u.gender = :gender AND u.id NOT IN :excludedIds")
    List<User> findCandidatesByPreferences(@Param("minAge") Integer minAge, 
                                         @Param("maxAge") Integer maxAge,
                                         @Param("gender") User.Gender gender,
                                         @Param("excludedIds") List<Long> excludedIds);
                                         
    /**
     * @brief 根據偏好設定查詢候選用戶（所有性別）
     * @param minAge 最小年齡
     * @param maxAge 最大年齡  
     * @param excludedIds 要排除的用戶ID列表
     * @return 符合條件的用戶列表
     */
    @Query("SELECT u FROM User u WHERE u.age BETWEEN :minAge AND :maxAge AND u.id NOT IN :excludedIds")
    List<User> findCandidatesByPreferencesAllGenders(@Param("minAge") Integer minAge, 
                                                    @Param("maxAge") Integer maxAge,
                                                    @Param("excludedIds") List<Long> excludedIds);
}