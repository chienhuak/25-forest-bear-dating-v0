package com.example.demo.model.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * @file UserDailyQuota.java
 * @brief 用戶每日額度實體類別
 * 
 * 記錄每個用戶每天的推薦額度使用情況，防止客戶端篡改額度資料。
 * 每天自動重置，確保額度系統的安全性和一致性。
 */
@Entity
@Table(name = "user_daily_quota", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "quota_date"}))
public class UserDailyQuota {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * @brief 用戶ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * @brief 額度日期（年-月-日）
     */
    @Column(name = "quota_date", nullable = false)
    private LocalDate quotaDate;
    
    /**
     * @brief 每日初始額度（預設20點）
     */
    @Column(name = "initial_quota", nullable = false)
    private Integer initialQuota = 20;
    
    /**
     * @brief 已使用額度
     */
    @Column(name = "used_quota", nullable = false)
    private Integer usedQuota = 0;
    
    /**
     * @brief 剩餘額度
     */
    @Column(name = "remaining_quota", nullable = false)
    private Integer remainingQuota = 20;
    
    /**
     * @brief 記錄創建時間
     */
    @Column(name = "created_at", nullable = false)
    private java.time.LocalDateTime createdAt;
    
    /**
     * @brief 記錄更新時間
     */
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    // 構造函數
    public UserDailyQuota() {
        this.createdAt = java.time.LocalDateTime.now();
        this.quotaDate = LocalDate.now();
    }
    
    public UserDailyQuota(Long userId) {
        this();
        this.userId = userId;
    }
    
    public UserDailyQuota(Long userId, LocalDate quotaDate) {
        this();
        this.userId = userId;
        this.quotaDate = quotaDate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getQuotaDate() {
        return quotaDate;
    }

    public void setQuotaDate(LocalDate quotaDate) {
        this.quotaDate = quotaDate;
    }

    public Integer getInitialQuota() {
        return initialQuota;
    }

    public void setInitialQuota(Integer initialQuota) {
        this.initialQuota = initialQuota;
        // 更新剩餘額度
        this.remainingQuota = initialQuota - usedQuota;
    }

    public Integer getUsedQuota() {
        return usedQuota;
    }

    public void setUsedQuota(Integer usedQuota) {
        this.usedQuota = usedQuota;
        // 更新剩餘額度
        this.remainingQuota = initialQuota - usedQuota;
        this.updatedAt = java.time.LocalDateTime.now();
    }

    public Integer getRemainingQuota() {
        return remainingQuota;
    }

    public void setRemainingQuota(Integer remainingQuota) {
        this.remainingQuota = remainingQuota;
    }

    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public java.time.LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(java.time.LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * @brief 使用額度
     * @param amount 要使用的額度數量
     * @return 是否成功使用額度
     */
    public boolean useQuota(Integer amount) {
        if (amount <= 0 || remainingQuota < amount) {
            return false;
        }
        
        this.usedQuota += amount;
        this.remainingQuota -= amount;
        this.updatedAt = java.time.LocalDateTime.now();
        return true;
    }
    
    /**
     * @brief 檢查是否有足夠額度
     * @param amount 需要檢查的額度數量
     * @return 是否有足夠額度
     */
    public boolean hasEnoughQuota(Integer amount) {
        return remainingQuota >= amount;
    }
    
    /**
     * @brief 重置每日額度
     */
    public void resetDailyQuota() {
        this.usedQuota = 0;
        this.remainingQuota = initialQuota;
        this.quotaDate = LocalDate.now();
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "UserDailyQuota{" +
                "id=" + id +
                ", userId=" + userId +
                ", quotaDate=" + quotaDate +
                ", initialQuota=" + initialQuota +
                ", usedQuota=" + usedQuota +
                ", remainingQuota=" + remainingQuota +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}