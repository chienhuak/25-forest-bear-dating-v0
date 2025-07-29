package com.example.demo.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * @file UserPreference.java
 * @brief 用戶偏好設定實體類別
 * 
 * 此類別定義用戶在配對中的偏好設定，包含年齡範圍和性別偏好。
 * 與 User 實體為一對一關係，使用 @MapsId 註解共享主鍵。
 */
@Entity
@Table(name = "user_preferences")
public class UserPreference {
    
    @Id
    @Column(name = "user_id")
    private Long userId;
    
    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
    
    @Column(name = "min_age", nullable = false)
    @NotNull(message = "最小年齡不能為空")
    @Min(value = 18, message = "最小年齡必須大於等於18歲")
    private Integer minAge = 18;
    
    @Column(name = "max_age", nullable = false)
    @NotNull(message = "最大年齡不能為空")
    @Max(value = 99, message = "最大年齡必須小於等於99歲")
    private Integer maxAge = 99;
    
    @Column(name = "preferred_gender", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "性別偏好不能為空")
    private PreferredGender preferredGender = PreferredGender.BOTH;
    
    /**
     * @brief 性別偏好枚舉類型
     * 
     * 定義用戶在配對中對於對方性別的偏好選項。
     */
    public enum PreferredGender {
        MALE("male"),
        FEMALE("female"), 
        BOTH("both");
        
        private final String value;
        
        /**
         * @brief 性別偏好枚舉建構子
         * @param value 性別偏好對應的字串值
         */
        PreferredGender(String value) {
            this.value = value;
        }
        
        /**
         * @brief 取得性別偏好的字串值
         * @return 性別偏好對應的字串值
         */
        public String getValue() {
            return value;
        }
    }
    
    /**
     * @brief 驗證年齡範圍的合理性
     * @return true 如果年齡範圍合理，false 否則
     * 
     * 檢查最小年齡是否小於等於最大年齡，確保年齡範圍設定的邏輯正確性。
     */
    @AssertTrue(message = "最小年齡必須小於等於最大年齡")
    private boolean isValidAgeRange() {
        return minAge == null || maxAge == null || minAge <= maxAge;
    }
    
    /**
     * @brief 預設建構子
     * 
     * JPA 要求的無參數建構子。
     */
    public UserPreference() {}
    
    /**
     * @brief 帶參數的建構子
     * @param user 關聯的用戶對象
     * @param minAge 最小年齡偏好
     * @param maxAge 最大年齡偏好
     * @param preferredGender 性別偏好
     * 
     * 建立用戶偏好設定物件，自動與指定的用戶建立關聯。
     */
    public UserPreference(User user, Integer minAge, Integer maxAge, PreferredGender preferredGender) {
        this.user = user;  // 只設置 User 對象，讓 @MapsId 自動處理 userId
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.preferredGender = preferredGender;
    }
    
    // Getters and Setters
    /**
     * @brief 取得用戶 ID
     * @return 用戶的唯一識別碼
     */
    public Long getUserId() { return userId; }
    
    /**
     * @brief 設定用戶 ID
     * @param userId 用戶的唯一識別碼
     */
    public void setUserId(Long userId) { this.userId = userId; }
    
    /**
     * @brief 取得關聯的用戶對象
     * @return 關聯的用戶對象
     */
    public User getUser() { return user; }
    
    /**
     * @brief 設定關聯的用戶對象
     * @param user 要關聯的用戶對象
     * 
     * 設定關聯的用戶對象，@MapsId 註解會自動處理 userId 的設定。
     */
    public void setUser(User user) { 
        this.user = user;  // 只設置 User 對象，讓 @MapsId 自動處理 userId
    }
    
    /**
     * @brief 取得最小年齡偏好
     * @return 配對對象的最小年齡
     */
    public Integer getMinAge() { return minAge; }
    
    /**
     * @brief 設定最小年齡偏好
     * @param minAge 配對對象的最小年齡
     */
    public void setMinAge(Integer minAge) { this.minAge = minAge; }
    
    /**
     * @brief 取得最大年齡偏好
     * @return 配對對象的最大年齡
     */
    public Integer getMaxAge() { return maxAge; }
    
    /**
     * @brief 設定最大年齡偏好
     * @param maxAge 配對對象的最大年齡
     */
    public void setMaxAge(Integer maxAge) { this.maxAge = maxAge; }
    
    /**
     * @brief 取得性別偏好
     * @return 配對對象的性別偏好
     */
    public PreferredGender getPreferredGender() { return preferredGender; }
    
    /**
     * @brief 設定性別偏好
     * @param preferredGender 配對對象的性別偏好
     */
    public void setPreferredGender(PreferredGender preferredGender) { this.preferredGender = preferredGender; }
}