package com.example.demo.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * @file SwipeRecord.java
 * @brief 滑動記錄實體類別
 * 
 * 此類別記錄用戶對其他用戶的滑動操作（喜歡或拒絕），用於配對系統中追蹤用戶行為。
 * 每個用戶對特定目標用戶只能進行一次滑動操作，通過資料庫約束確保唯一性。
 */
@Entity
@Table(
    name = "swipe_records",
    uniqueConstraints = @UniqueConstraint(columnNames = {"swiper_id", "swiped_id"})
)
public class SwipeRecord {
    
    /**
     * @brief 滑動記錄的唯一識別碼
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * @brief 執行滑動操作的用戶
     * 
     * 與 User 實體的多對一關聯，表示執行滑動動作的用戶。
     */
    @ManyToOne
    @JoinColumn(name = "swiper_id", nullable = false)
    private User swiper;
    
    /**
     * @brief 被滑動的目標用戶
     * 
     * 與 User 實體的多對一關聯，表示被滑動的目標用戶。
     */
    @ManyToOne
    @JoinColumn(name = "swiped_id", nullable = false)
    private User swiped;
    
    /**
     * @brief 滑動操作類型標記
     * 
     * true 表示喜歡（向右滑），false 表示拒絕（向左滑）。
     */
    @Column(name = "is_like", nullable = false)
    private Boolean isLike;
    
    /**
     * @brief 滑動操作的創建時間
     * 
     * 記錄滑動操作發生的時間，用於配額限制和統計分析。
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * @brief 實體持久化前的回調方法
     * 
     * 在滑動記錄首次儲存到資料庫前自動設定創建時間。
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    /**
     * @brief 預設建構子
     * 
     * JPA 要求的無參數建構子。
     */
    public SwipeRecord() {}
    
    /**
     * @brief 帶參數的建構子
     * @param swiper 執行滑動操作的用戶
     * @param swiped 被滑動的目標用戶
     * @param isLike 滑動操作類型（true=喜歡，false=拒絕）
     * 
     * 建立滑動記錄物件，記錄用戶的滑動行為。
     */
    public SwipeRecord(User swiper, User swiped, Boolean isLike) {
        this.swiper = swiper;
        this.swiped = swiped;
        this.isLike = isLike;
    }
    
    // Getters and Setters
    /**
     * @brief 取得滑動記錄 ID
     * @return 滑動記錄的唯一識別碼
     */
    public Long getId() { return id; }
    
    /**
     * @brief 設定滑動記錄 ID
     * @param id 滑動記錄的唯一識別碼
     */
    public void setId(Long id) { this.id = id; }
    
    /**
     * @brief 取得執行滑動操作的用戶
     * @return 執行滑動操作的用戶對象
     */
    public User getSwiper() { return swiper; }
    
    /**
     * @brief 設定執行滑動操作的用戶
     * @param swiper 執行滑動操作的用戶對象
     */
    public void setSwiper(User swiper) { this.swiper = swiper; }
    
    /**
     * @brief 取得被滑動的目標用戶
     * @return 被滑動的目標用戶對象
     */
    public User getSwiped() { return swiped; }
    
    /**
     * @brief 設定被滑動的目標用戶
     * @param swiped 被滑動的目標用戶對象
     */
    public void setSwiped(User swiped) { this.swiped = swiped; }
    
    /**
     * @brief 取得滑動操作類型
     * @return 滑動操作類型（true=喜歡，false=拒絕）
     */
    public Boolean getIsLike() { return isLike; }
    
    /**
     * @brief 設定滑動操作類型
     * @param isLike 滑動操作類型（true=喜歡，false=拒絕）
     */
    public void setIsLike(Boolean isLike) { this.isLike = isLike; }
    
    /**
     * @brief 取得滑動操作創建時間
     * @return 滑動操作的創建時間
     */
    public LocalDateTime getCreatedAt() { return createdAt; }
    
    /**
     * @brief 設定滑動操作創建時間
     * @param createdAt 滑動操作的創建時間
     */
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}