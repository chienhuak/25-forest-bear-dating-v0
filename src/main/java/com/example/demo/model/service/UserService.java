package com.example.demo.model.service;

import com.example.demo.model.dto.UserRegistrationRequest;
import com.example.demo.model.dto.UserLoginRequest;
import com.example.demo.model.dto.UserResponse;
import com.example.demo.model.entity.User;
import com.example.demo.model.entity.UserPreference;
import com.example.demo.model.repository.UserRepository;
import com.example.demo.model.repository.UserPreferenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.time.LocalDateTime;

/**
 * @file UserService.java
 * @brief 用戶服務層類別，負責處理用戶相關的業務邏輯
 * 
 * 提供用戶註冊、登入、資料查詢及更新等功能。
 * 同時負責管理用戶的偏好設定，確保資料一致性和交易的原子性。
 */
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserPreferenceRepository userPreferenceRepository;
    
    /**
     * @brief 用戶註冊功能
     * @param request 用戶註冊請求資料
     * @return 註冊成功後的用戶資訊回應
     * @throws RuntimeException 當用戶名已存在時拋出
     * 
     * 處理用戶註冊流程，包含用戶名唯一性檢查、用戶資料創建及偏好設定。
     * 使用交易註解確保資料一致性。
     */
    @Transactional
    public UserResponse register(UserRegistrationRequest request) {
        // 檢查用戶名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用戶名已存在");
        }
        
        // 創建用戶
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword()); // 注意：實際項目中應該加密密碼
        user.setName(request.getName());
        user.setAge(request.getAge());
        user.setGender(request.getGender());
        user.setBio(request.getBio());
        
        // 保存用戶
        user = userRepository.save(user);
        
        // 創建用戶偏好設定
        UserPreference preference = new UserPreference();
        preference.setUser(user);  // 只設置 User 對象，讓 @MapsId 自動處理主鍵
        preference.setMinAge(request.getMinAge());
        preference.setMaxAge(request.getMaxAge());
        preference.setPreferredGender(request.getPreferredGender());
        
        // 保存偏好設定
        preference = userPreferenceRepository.save(preference);
        
        return new UserResponse(user, preference);
    }
    
    /**
     * @brief 用戶登入功能
     * @param request 用戶登入請求資料
     * @return 登入成功後的用戶資訊回應
     * @throws RuntimeException 當用戶名或密碼錯誤時拋出
     * 
     * 驗證用戶登入資訊，成功後返回用戶資訊及偏好設定。
     */
    public UserResponse login(UserLoginRequest request) {
        Optional<User> userOpt = userRepository.findByUsernameAndPassword(
            request.getUsername(), 
            request.getPassword()
        );
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("用戶名或密碼錯誤");
        }
        
        User user = userOpt.get();
        
        // 記錄最新登入時間
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        
        UserPreference preference = userPreferenceRepository.findByUserId(user.getId()).orElse(null);
        
        return new UserResponse(user, preference);
    }
    
    /**
     * @brief 根據用戶 ID 獲取用戶資訊
     * @param userId 用戶的唯一識別碼
     * @return 用戶資訊回應
     * @throws RuntimeException 當用戶不存在時拋出
     * 
     * 查詢指定 ID 的用戶資訊，包含基本資料和偏好設定。
     */
    public UserResponse getUserById(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("用戶不存在");
        }
        
        User user = userOpt.get();
        UserPreference preference = userPreferenceRepository.findByUserId(userId).orElse(null);
        
        return new UserResponse(user, preference);
    }
    
    /**
     * @brief 更新用戶資料
     * @param userId 要更新的用戶 ID
     * @param request 包含更新資訊的請求物件
     * @return 更新後的用戶資訊回應
     * @throws RuntimeException 當用戶不存在時拋出
     * 
     * 部分更新用戶的基本資訊和偏好設定，只更新提供的非 null 值。
     * 使用交易註解確保資料更新的一致性。
     */
    @Transactional
    public UserResponse updateProfile(Long userId, UserRegistrationRequest request) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("用戶不存在");
        }
        
        User user = userOpt.get();
        
        // 更新用戶基本資訊
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getAge() != null) {
            user.setAge(request.getAge());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        
        user = userRepository.save(user);
        
        // 更新偏好設定
        UserPreference preference = userPreferenceRepository.findByUserId(userId)
            .orElse(new UserPreference(user, 18, 99, UserPreference.PreferredGender.BOTH));
        
        if (request.getMinAge() != null) {
            preference.setMinAge(request.getMinAge());
        }
        if (request.getMaxAge() != null) {
            preference.setMaxAge(request.getMaxAge());
        }
        if (request.getPreferredGender() != null) {
            preference.setPreferredGender(request.getPreferredGender());
        }
        
        preference = userPreferenceRepository.save(preference);
        
        return new UserResponse(user, preference);
    }
    
    /**
     * @brief 檢查指定 ID 的用戶是否存在
     * @param userId 要檢查的用戶 ID
     * @return true 如果用戶存在，false 否則
     * 
     * 快速檢查用戶是否存在，不需要加載完整的用戶資料。
     */
    public boolean userExists(Long userId) {
        return userRepository.existsById(userId);
    }
    
    /**
     * @brief 檢查用戶名是否可用
     * @param username 要檢查的用戶名
     * @return true 如果用戶名可用，false 如果已被使用
     * 
     * 在用戶註冊或更新資料前檢查用戶名是否已被使用。
     */
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }
}