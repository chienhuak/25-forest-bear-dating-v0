package com.example.demo.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @file User.java
 * @brief 用戶實體類別，代表系統中的用戶資料
 * 
 * 此類別使用 JPA 註解定義用戶的資料庫映射，包含用戶的基本資訊如
 * 用戶名、密碼、姓名、年齡、性別、個人簡介等。同時包含創建和更新時間的自動管理。
 */
@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 50)
    @NotBlank(message = "用戶名不能為空")
    @Size(min = 3, max = 50, message = "用戶名長度必須在3-50字符之間")
    private String username;
    
    @Column(nullable = false)
    @NotBlank(message = "密碼不能為空")
    @Size(min = 6, message = "密碼長度至少6位")
    private String password;
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "姓名不能為空")
    @Size(max = 100, message = "姓名長度不能超過100字符")
    private String name;
    
    @Column(nullable = false)
    @NotNull(message = "年齡不能為空")
    @Min(value = 18, message = "年齡必須大於等於18歲")
    @Max(value = 99, message = "年齡必須小於等於99歲")
    private Integer age;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "性別不能為空")
    private Gender gender;
    
    @Column(columnDefinition = "TEXT")
    @Size(max = 500, message = "個人簡介不能超過500字符")
    private String bio;
    
    @Column(name = "photo_url", length = 500)
    private String photoUrl;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
    
    @Transient
    private Double compatibilityScore;
    
    @Transient
    private List<String> interests;
    
    /**
     * @brief 性別枚舉類型
     * 
     * 定義用戶可選擇的性別選項，包含對應的字串值用於資料庫儲存。
     */
    public enum Gender {
        MALE("male"),
        FEMALE("female");
        
        private final String value;
        
        /**
         * @brief 性別枚舉建構子
         * @param value 性別對應的字串值
         */
        Gender(String value) {
            this.value = value;
        }
        
        /**
         * @brief 取得性別的字串值
         * @return 性別對應的字串值
         */
        public String getValue() {
            return value;
        }
    }
    
    /**
     * @brief 實體持久化前的回調方法
     * 
     * 在用戶資料首次儲存到資料庫前自動設定創建時間和更新時間。
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * @brief 實體更新前的回調方法
     * 
     * 在用戶資料更新前自動更新修改時間。
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * @brief 預設建構子
     * 
     * JPA 要求的無參數建構子。
     */
    public User() {}
    
    /**
     * @brief 帶參數的建構子
     * @param username 用戶名
     * @param password 密碼
     * @param name 姓名
     * @param age 年齡
     * @param gender 性別
     * 
     * 建立用戶物件時設定基本必要資訊。
     */
    public User(String username, String password, String name, Integer age, Gender gender) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.age = age;
        this.gender = gender;
    }
    
    // Getters and Setters
    /**
     * @brief 取得用戶 ID
     * @return 用戶的唯一識別碼
     */
    public Long getId() { return id; }
    
    /**
     * @brief 設定用戶 ID
     * @param id 用戶的唯一識別碼
     */
    public void setId(Long id) { this.id = id; }
    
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
    
    /**
     * @brief 取得姓名
     * @return 用戶姓名
     */
    public String getName() { return name; }
    
    /**
     * @brief 設定姓名
     * @param name 用戶姓名
     */
    public void setName(String name) { this.name = name; }
    
    /**
     * @brief 取得年齡
     * @return 用戶年齡
     */
    public Integer getAge() { return age; }
    
    /**
     * @brief 設定年齡
     * @param age 用戶年齡
     */
    public void setAge(Integer age) { this.age = age; }
    
    /**
     * @brief 取得性別
     * @return 用戶性別
     */
    public Gender getGender() { return gender; }
    
    /**
     * @brief 設定性別
     * @param gender 用戶性別
     */
    public void setGender(Gender gender) { this.gender = gender; }
    
    /**
     * @brief 取得個人簡介
     * @return 用戶個人簡介
     */
    public String getBio() { return bio; }
    
    /**
     * @brief 設定個人簡介
     * @param bio 用戶個人簡介
     */
    public void setBio(String bio) { this.bio = bio; }
    
    /**
     * @brief 取得照片網址
     * @return 用戶照片網址
     */
    public String getPhotoUrl() { return photoUrl; }
    
    /**
     * @brief 設定照片網址
     * @param photoUrl 用戶照片網址
     */
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    
    /**
     * @brief 取得創建時間
     * @return 用戶資料創建時間
     */
    public LocalDateTime getCreatedAt() { return createdAt; }
    
    /**
     * @brief 設定創建時間
     * @param createdAt 用戶資料創建時間
     */
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    /**
     * @brief 取得更新時間
     * @return 用戶資料最後更新時間
     */
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    /**
     * @brief 設定更新時間
     * @param updatedAt 用戶資料最後更新時間
     */
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    /**
     * @brief 取得最新登入時間
     * @return 用戶最新登入時間
     */
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    
    /**
     * @brief 設定最新登入時間
     * @param lastLoginAt 用戶最新登入時間
     */
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    
    /**
     * @brief 取得兼容性分數
     * @return 用戶兼容性分數
     */
    public Double getCompatibilityScore() { return compatibilityScore; }
    
    /**
     * @brief 將推薦用戶分數設定到用戶物件
     * @param compatibilityScore 相容性分數，範圍 0.0-1.0，用於推薦排序
     * 
     * 此方法在推薦引擎計算候選人相容性時使用，分數基於年齡差異(年齡差異越小，分數越高)、
     * 個人簡介完整性、興趣匹配度、照片存在性等因素計算得出。
     * 分數越高表示相容性越好，將優先推薦給用戶。
     * 注意：此分數為臨時計算值，不會儲存到資料庫中。
     */
    public void setCompatibilityScore(Double compatibilityScore) { this.compatibilityScore = compatibilityScore; }
    
    /**
     * @brief 取得用戶興趣列表
     * @return 用戶的興趣標籤列表
     */
    public List<String> getInterests() { return interests; }
    
    /**
     * @brief 設定用戶興趣列表
     * @param interests 用戶的興趣標籤列表
     */
    public void setInterests(List<String> interests) { this.interests = interests; }
}