package com.example.demo.model.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * @file UserLoginRequest.java
 * @brief 用戶登入請求的數據傳輸物件
 * 
 * 包含用戶登入所需的基本資訊，使用 Bean Validation 進行輸入驗證。
 * 簡化版本的請求物件，只包含用戶名和密碼。
 */
public class UserLoginRequest {
    
    @NotBlank(message = "用戶名不能為空")
    private String username;
    
    @NotBlank(message = "密碼不能為空")
    private String password;
    
    /**
     * @brief 預設建構子
     * 
     * 用於 JSON 反序列化和 Spring 框架的物件創建。
     */
    public UserLoginRequest() {}
    
    /**
     * @brief 帶參數的建構子
     * @param username 用戶名
     * @param password 密碼
     * 
     * 建立包含登入資訊的請求物件。
     */
    public UserLoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    // Getters and Setters
    /**
     * @brief 取得用戶名
     * @return 用戶名
     */
    public String getUsername() { return username; }
    
    /**
     * @brief 設定用戶名
     * @param username 用戶名
     */
    public void setUsername(String username) { this.username = username; }
    
    /**
     * @brief 取得密碼
     * @return 用戶密碼
     */
    public String getPassword() { return password; }
    
    /**
     * @brief 設定密碼
     * @param password 用戶密碼
     */
    public void setPassword(String password) { this.password = password; }
}