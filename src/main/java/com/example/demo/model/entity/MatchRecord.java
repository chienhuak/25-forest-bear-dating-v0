package com.example.demo.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * @file MatchRecord.java
 * @brief 配對記錄實體類別
 * 
 * 此類別記錄成功配對的用戶關係，當兩個用戶互相喜歡時創建。
 * 為確保每對用戶只有一個配對記錄，使用資料庫唯一約束並統一用戶ID順序。
 */
@Entity
@Table(
    name = "match_records",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user1_id", "user2_id"})
)
public class MatchRecord {
    
    /**
     * @brief 配對記錄的唯一識別碼
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * @brief 配對中的第一個用戶
     * 
     * 按 ID 順序排列，ID 較小的用戶作為 user1，確保記錄的唯一性。
     */
    @ManyToOne
    @JoinColumn(name = "user1_id", nullable = false)
    private User user1;
    
    /**
     * @brief 配對中的第二個用戶
     * 
     * 按 ID 順序排列，ID 較大的用戶作為 user2，確保記錄的唯一性。
     */
    @ManyToOne
    @JoinColumn(name = "user2_id", nullable = false)
    private User user2;
    
    /**
     * @brief 配對成功的時間
     * 
     * 記錄雙方互相喜歡、配對成功的時間點。
     */
    @Column(name = "matched_at", nullable = false, updatable = false)
    private LocalDateTime matchedAt;
    
    /**
     * @brief 配對關係是否有效
     * 
     * 標記配對關係是否仍然有效，可用於軟刪除場景。
     */
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    /**
     * @brief 實體持久化前的回調方法
     * 
     * 在配對記錄首次儲存到資料庫前自動設定配對時間。
     */
    @PrePersist
    protected void onCreate() {
        matchedAt = LocalDateTime.now();
    }
    
    /**
     * @brief 預設建構子
     * 
     * JPA 要求的無參數建構子。
     */
    public MatchRecord() {}
    
    /**
     * @brief 帶參數的建構子
     * @param user1 配對中的一個用戶
     * @param user2 配對中的另一個用戶
     * 
     * 建立配對記錄物件，自動按用戶ID大小順序排列，確保資料唯一性。
     */
    public MatchRecord(User user1, User user2) {
        if (user1.getId() < user2.getId()) {
            this.user1 = user1;
            this.user2 = user2;
        } else {
            this.user1 = user2;
            this.user2 = user1;
        }
        this.isActive = true;
    }
    
    // Getters and Setters
    /**
     * @brief 取得配對記錄 ID
     * @return 配對記錄的唯一識別碼
     */
    public Long getId() { return id; }
    
    /**
     * @brief 設定配對記錄 ID
     * @param id 配對記錄的唯一識別碼
     */
    public void setId(Long id) { this.id = id; }
    
    /**
     * @brief 取得配對中的第一個用戶
     * @return 配對中的第一個用戶對象
     */
    public User getUser1() { return user1; }
    
    /**
     * @brief 設定配對中的第一個用戶
     * @param user1 配對中的第一個用戶對象
     */
    public void setUser1(User user1) { this.user1 = user1; }
    
    /**
     * @brief 取得配對中的第二個用戶
     * @return 配對中的第二個用戶對象
     */
    public User getUser2() { return user2; }
    
    /**
     * @brief 設定配對中的第二個用戶
     * @param user2 配對中的第二個用戶對象
     */
    public void setUser2(User user2) { this.user2 = user2; }
    
    /**
     * @brief 取得配對成功時間
     * @return 配對成功的時間
     */
    public LocalDateTime getMatchedAt() { return matchedAt; }
    
    /**
     * @brief 設定配對成功時間
     * @param matchedAt 配對成功的時間
     */
    public void setMatchedAt(LocalDateTime matchedAt) { this.matchedAt = matchedAt; }
    
    /**
     * @brief 取得配對關係有效狀態
     * @return 配對關係是否有效
     */
    public Boolean getIsActive() { return isActive; }
    
    /**
     * @brief 設定配對關係有效狀態
     * @param isActive 配對關係是否有效
     */
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}