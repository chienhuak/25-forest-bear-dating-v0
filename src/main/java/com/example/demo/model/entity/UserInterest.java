package com.example.demo.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * @file UserInterest.java
 * @brief 用戶興趣實體類別，代表用戶的興趣標籤
 * 
 * 此類別使用 JPA 註解定義用戶興趣的資料庫映射，包含興趣名稱
 * 和與用戶的關聯關係。同時包含創建時間的自動管理。
 */
@Entity
@Table(name = "user_interests")
public class UserInterest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(nullable = false, length = 50)
    @NotBlank(message = "興趣名稱不能為空")
    @Size(max = 50, message = "興趣名稱不能超過50字符")
    private String interestName;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * @brief 預設建構子
     * 
     * JPA 要求的無參數建構子。
     */
    public UserInterest() {}
    
    /**
     * @brief 帶參數的建構子
     * @param userId 用戶ID
     * @param interestName 興趣名稱
     * 
     * 建立用戶興趣物件時設定基本必要資訊。
     */
    public UserInterest(Long userId, String interestName) {
        this.userId = userId;
        this.interestName = interestName;
    }
    
    /**
     * @brief 實體持久化前的回調方法
     * 
     * 在用戶興趣資料首次儲存到資料庫前自動設定創建時間。
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    /**
     * @brief 取得興趣ID
     * @return 興趣的唯一識別碼
     */
    public Long getId() { return id; }
    
    /**
     * @brief 設定興趣ID
     * @param id 興趣的唯一識別碼
     */
    public void setId(Long id) { this.id = id; }
    
    /**
     * @brief 取得用戶ID
     * @return 關聯的用戶ID
     */
    public Long getUserId() { return userId; }
    
    /**
     * @brief 設定用戶ID
     * @param userId 關聯的用戶ID
     */
    public void setUserId(Long userId) { this.userId = userId; }
    
    /**
     * @brief 取得興趣名稱
     * @return 興趣標籤名稱
     */
    public String getInterestName() { return interestName; }
    
    /**
     * @brief 設定興趣名稱
     * @param interestName 興趣標籤名稱
     */
    public void setInterestName(String interestName) { this.interestName = interestName; }
    
    /**
     * @brief 取得創建時間
     * @return 興趣資料創建時間
     */
    public LocalDateTime getCreatedAt() { return createdAt; }
    
    /**
     * @brief 設定創建時間
     * @param createdAt 興趣資料創建時間
     */
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
} 