package com.example.demo.model.dto;

import com.example.demo.model.entity.User.Gender;
import com.example.demo.model.entity.UserPreference.PreferredGender;
import jakarta.validation.constraints.*;

/**
 * @file UserRegistrationRequest.java
 * @brief 用戶註冊請求的数據傳輸物件
 * 
 * 包含用戶註冊所需的所有資訊，包括基本資料和偏好設定。
 * 使用 Bean Validation 註解進行輸入驗證，確保資料的有效性和完整性。
 */
public class UserRegistrationRequest {
    
    @NotBlank(message = "用戶名不能為空")
    @Size(min = 3, max = 50, message = "用戶名長度必須在3-50字符之間")
    private String username;
    
    @NotBlank(message = "密碼不能為空")
    @Size(min = 6, message = "密碼長度至少6位")
    private String password;
    
    @NotBlank(message = "姓名不能為空")
    @Size(max = 100, message = "姓名長度不能超過100字符")
    private String name;
    
    @NotNull(message = "年齡不能為空")
    @Min(value = 18, message = "年齡必須大於等於18歲")
    @Max(value = 99, message = "年齡必須小於等於99歲")
    private Integer age;
    
    @NotNull(message = "性別不能為空")
    private Gender gender;
    
    @Size(max = 500, message = "個人簡介不能超過500字符")
    private String bio;
    
    // 偏好設定（可選）
    @Min(value = 18, message = "最小年齡必須大於等於18歲")
    private Integer minAge = 18;
    
    @Max(value = 99, message = "最大年齡必須小於等於99歲")
    private Integer maxAge = 99;
    
    private PreferredGender preferredGender = PreferredGender.BOTH;
    
    /**
     * @brief 預設建構子
     * 
     * 用於 JSON 反序列化和 Spring 框架的物件創建。
     */
    public UserRegistrationRequest() {}
    
    /**
     * @brief 帶基本參數的建構子
     * @param username 用戶名
     * @param password 密碼
     * @param name 姓名
     * @param age 年齡
     * @param gender 性別
     * 
     * 建立包含基本資訊的註冊請求物件，偏好設定使用預設值。
     */
    public UserRegistrationRequest(String username, String password, String name, Integer age, Gender gender) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.age = age;
        this.gender = gender;
    }
    
    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    
    public Integer getMinAge() { return minAge; }
    public void setMinAge(Integer minAge) { this.minAge = minAge; }
    
    public Integer getMaxAge() { return maxAge; }
    public void setMaxAge(Integer maxAge) { this.maxAge = maxAge; }
    
    public PreferredGender getPreferredGender() { return preferredGender; }
    public void setPreferredGender(PreferredGender preferredGender) { this.preferredGender = preferredGender; }
}