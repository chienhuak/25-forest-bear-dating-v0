package com.example.demo.model.dto;

import jakarta.validation.constraints.NotNull;

/**
 * @file SwipeRequest.java
 * @brief 滑動操作請求資料傳輸物件
 * 
 * 用於封裝用戶的滑動操作請求資料，包含目標用戶ID和操作類型。
 * 支援輸入驗證，確保資料的完整性和有效性。
 */
public class SwipeRequest {
    
    /**
     * @brief 目標用戶的唯一識別碼
     * 
     * 表示被滑動的目標用戶ID，不可為空。
     */
    @NotNull(message = "目標用戶ID不能為空")
    private Long targetUserId;
    
    /**
     * @brief 滑動操作類型標記
     * 
     * true 表示喜歡（向右滑），false 表示拒絕（向左滑）。
     */
    @NotNull(message = "喜歡標記不能為空")
    private Boolean isLike;
    
    /**
     * @brief 預設建構子
     * 
     * JSON 反序列化所需的無參數建構子。
     */
    public SwipeRequest() {}
    
    /**
     * @brief 帶參數的建構子
     * @param targetUserId 目標用戶的唯一識別碼
     * @param isLike 滑動操作類型（true=喜歡，false=拒絕）
     * 
     * 建立滑動請求物件，包含所有必要的滑動操作資訊。
     */
    public SwipeRequest(Long targetUserId, Boolean isLike) {
        this.targetUserId = targetUserId;
        this.isLike = isLike;
    }
    
    // Getters and Setters
    /**
     * @brief 取得目標用戶ID
     * @return 目標用戶的唯一識別碼
     */
    public Long getTargetUserId() { return targetUserId; }
    
    /**
     * @brief 設定目標用戶ID
     * @param targetUserId 目橇用戶的唯一識別碼
     */
    public void setTargetUserId(Long targetUserId) { this.targetUserId = targetUserId; }
    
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
}