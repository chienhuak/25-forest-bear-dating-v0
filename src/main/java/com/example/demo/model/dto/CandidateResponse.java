package com.example.demo.model.dto;

/**
 * @file CandidateResponse.java
 * @brief 候選人資訊回應資料傳輸物件
 * 
 * 用於封裝配對系統中候選人的詳細資訊，包含用戶基本資料和相容性分數。
 * 用於前端顯示推薦的配對候選人列表。
 */
public class CandidateResponse {
    
    /**
     * @brief 候選人的唯一識別碼
     */
    private Long userId;
    
    /**
     * @brief 候選人的姓名
     */
    private String name;
    
    /**
     * @brief 候選人的年齡
     */
    private Integer age;
    
    /**
     * @brief 候選人的性別
     */
    private String gender;
    
    /**
     * @brief 候選人的個人簡介
     */
    private String bio;
    
    /**
     * @brief 候選人的照片網址
     */
    private String photoUrl;
    
    /**
     * @brief 與當前用戶的相容性分數
     * 
     * 由推薦引擎計算的配對相容性分數，範圍 0.0-1.0。
     */
    private Double compatibilityScore;
    
    /**
     * @brief 預設建構子
     * 
     * JSON 序列化所需的無參數建構子。
     */
    public CandidateResponse() {}
    
    /**
     * @brief 帶參數的建構子
     * @param userId 候選人的唯一識別碼
     * @param name 候選人的姓名
     * @param age 候選人的年齡
     * @param gender 候選人的性別
     * @param bio 候選人的個人簡介
     * @param photoUrl 候選人的照片網址
     * @param compatibilityScore 相容性分數
     * 
     * 建立完整的候選人資訊回應物件。
     */
    public CandidateResponse(Long userId, String name, Integer age, String gender, String bio, String photoUrl, Double compatibilityScore) {
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.bio = bio;
        this.photoUrl = photoUrl;
        this.compatibilityScore = compatibilityScore;
    }
    
    // Getters and Setters
    /**
     * @brief 取得候選人ID
     * @return 候選人的唯一識別碼
     */
    public Long getUserId() { return userId; }
    
    /**
     * @brief 設定候選人ID
     * @param userId 候選人的唯一識別碼
     */
    public void setUserId(Long userId) { this.userId = userId; }
    
    /**
     * @brief 取得候選人姓名
     * @return 候選人的姓名
     */
    public String getName() { return name; }
    
    /**
     * @brief 設定候選人姓名
     * @param name 候選人的姓名
     */
    public void setName(String name) { this.name = name; }
    
    /**
     * @brief 取得候選人年齡
     * @return 候選人的年齡
     */
    public Integer getAge() { return age; }
    
    /**
     * @brief 設定候選人年齡
     * @param age 候選人的年齡
     */
    public void setAge(Integer age) { this.age = age; }
    
    /**
     * @brief 取得候選人性別
     * @return 候選人的性別
     */
    public String getGender() { return gender; }
    
    /**
     * @brief 設定候選人性別
     * @param gender 候選人的性別
     */
    public void setGender(String gender) { this.gender = gender; }
    
    /**
     * @brief 取得候選人個人簡介
     * @return 候選人的個人簡介
     */
    public String getBio() { return bio; }
    
    /**
     * @brief 設定候選人個人簡介
     * @param bio 候選人的個人簡介
     */
    public void setBio(String bio) { this.bio = bio; }
    
    /**
     * @brief 取得候選人照片網址
     * @return 候選人的照片網址
     */
    public String getPhotoUrl() { return photoUrl; }
    
    /**
     * @brief 設定候選人照片網址
     * @param photoUrl 候選人的照片網址
     */
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    
    /**
     * @brief 取得相容性分數
     * @return 與當前用戶的相容性分數
     */
    public Double getCompatibilityScore() { return compatibilityScore; }
    
    /**
     * @brief 設定相容性分數
     * @param compatibilityScore 與當前用戶的相容性分數
     */
    public void setCompatibilityScore(Double compatibilityScore) { this.compatibilityScore = compatibilityScore; }
}