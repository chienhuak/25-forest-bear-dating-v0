package com.example.demo.model.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @file UserDisplayRecord.java
 * @brief 用戶顯示記錄實體類別
 * 
 * 記錄哪些用戶已經被顯示給特定用戶，避免重複推薦相同的用戶。
 * 每天重置，確保用戶每天都能看到新的推薦。
 */
@Entity
@Table(name = "user_display_record", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"viewer_id", "displayed_user_id", "display_date"}))
public class UserDisplayRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * @brief 查看者用戶ID
     */
    @Column(name = "viewer_id", nullable = false)
    private Long viewerId;
    
    /**
     * @brief 被顯示的用戶ID
     */
    @Column(name = "displayed_user_id", nullable = false)
    private Long displayedUserId;
    
    /**
     * @brief 顯示日期（年-月-日）
     */
    @Column(name = "display_date", nullable = false)
    private LocalDate displayDate;
    
    /**
     * @brief 記錄創建時間
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    // 構造函數
    public UserDisplayRecord() {
        this.createdAt = LocalDateTime.now();
        this.displayDate = LocalDate.now();
    }
    
    public UserDisplayRecord(Long viewerId, Long displayedUserId) {
        this();
        this.viewerId = viewerId;
        this.displayedUserId = displayedUserId;
    }
    
    public UserDisplayRecord(Long viewerId, Long displayedUserId, LocalDate displayDate) {
        this();
        this.viewerId = viewerId;
        this.displayedUserId = displayedUserId;
        this.displayDate = displayDate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getViewerId() {
        return viewerId;
    }

    public void setViewerId(Long viewerId) {
        this.viewerId = viewerId;
    }

    public Long getDisplayedUserId() {
        return displayedUserId;
    }

    public void setDisplayedUserId(Long displayedUserId) {
        this.displayedUserId = displayedUserId;
    }

    public LocalDate getDisplayDate() {
        return displayDate;
    }

    public void setDisplayDate(LocalDate displayDate) {
        this.displayDate = displayDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "UserDisplayRecord{" +
                "id=" + id +
                ", viewerId=" + viewerId +
                ", displayedUserId=" + displayedUserId +
                ", displayDate=" + displayDate +
                ", createdAt=" + createdAt +
                '}';
    }
}