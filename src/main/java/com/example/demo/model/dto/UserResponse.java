package com.example.demo.model.dto;

import com.example.demo.model.entity.User;
import com.example.demo.model.entity.UserPreference;
import java.time.LocalDateTime;

/**
 * @file UserResponse.java
 * @brief 用戶資訊回應的數據傳輸物件
 * 
 * 用於封裝用戶資訊和偏好設定，提供給前端使用。
 * 將內部實體的數據轉換為適合 API 回應的格式，隱藏內部實現細節。
 */
public class UserResponse {
    
    private Long id;
    private String username;
    private String name;
    private Integer age;
    private String gender;
    private String bio;
    private String photoUrl;
    private LocalDateTime lastLoginAt;
    
    // 偏好設定
    private Integer minAge;
    private Integer maxAge;
    private String preferredGender;
   
    /**
     * @brief 預設建構子
     * 
     * 用於 JSON 序列化和 Spring 框架的物件創建。
     */
    public UserResponse() {}
    
    /**
     * @brief 帶用戶和偏好設定的建構子
     * @param user 用戶實體物件
     * @param preference 用戶偏好設定實體，可為 null
     * 
     * 從用戶實體和偏好設定創建回應物件，自動轉換枚舉值為字串。
     */
    public UserResponse(User user, UserPreference preference) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.name = user.getName();
        this.age = user.getAge();
        this.gender = user.getGender().getValue();
        this.bio = user.getBio();
        this.photoUrl = user.getPhotoUrl();
        this.lastLoginAt = user.getLastLoginAt();
        
        if (preference != null) {
            this.minAge = preference.getMinAge();
            this.maxAge = preference.getMaxAge();
            this.preferredGender = preference.getPreferredGender().getValue();
        }
    }
    
    /**
     * @brief 從用戶實體創建基本回應物件的靜態工廠方法
     * @param user 用戶實體物件
     * @return 只包含基本用戶資訊的回應物件
     * 
     * 當不需要偏好設定或偏好設定不存在時使用。
     */
    public static UserResponse fromUser(User user) {
        UserResponse response = new UserResponse();
        response.id = user.getId();
        response.username = user.getUsername();
        response.name = user.getName();
        response.age = user.getAge();
        response.gender = user.getGender().getValue();
        response.bio = user.getBio();
        response.photoUrl = user.getPhotoUrl();
        response.lastLoginAt = user.getLastLoginAt();
        return response;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    
    public Integer getMinAge() { return minAge; }
    public void setMinAge(Integer minAge) { this.minAge = minAge; }
    
    public Integer getMaxAge() { return maxAge; }
    public void setMaxAge(Integer maxAge) { this.maxAge = maxAge; }
    
    public String getPreferredGender() { return preferredGender; }
    public void setPreferredGender(String preferredGender) { this.preferredGender = preferredGender; }
}