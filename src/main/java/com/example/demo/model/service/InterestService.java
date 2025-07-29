package com.example.demo.model.service;

import com.example.demo.model.entity.UserInterest;
import com.example.demo.model.repository.UserInterestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @file InterestService.java
 * @brief 用戶興趣服務層類別
 * 
 * 提供用戶興趣相關的業務邏輯處理，包含興趣的增刪查改功能。
 * 確保資料一致性和交易的原子性。
 */
@Service
public class InterestService {
    
    @Autowired
    private UserInterestRepository userInterestRepository;
    
    /**
     * @brief 獲取用戶的所有興趣名稱
     * @param userId 用戶ID
     * @return 興趣名稱列表
     */
    public List<String> getUserInterests(Long userId) {
        return userInterestRepository.findInterestNamesByUserId(userId);
    }
    
    /**
     * @brief 新增用戶興趣
     * @param userId 用戶ID
     * @param interestName 興趣名稱
     * @return 是否新增成功
     */
    @Transactional
    public boolean addUserInterest(Long userId, String interestName) {
        // 檢查興趣是否已存在
        if (userInterestRepository.existsByUserIdAndInterestName(userId, interestName)) {
            return false; // 興趣已存在
        }
        
        // 創建新的用戶興趣
        UserInterest userInterest = new UserInterest(userId, interestName);
        userInterestRepository.save(userInterest);
        return true;
    }
    
    /**
     * @brief 刪除用戶興趣
     * @param userId 用戶ID
     * @param interestName 興趣名稱
     * @return 是否刪除成功
     */
    @Transactional
    public boolean removeUserInterest(Long userId, String interestName) {
        List<UserInterest> interests = userInterestRepository.findByUserId(userId);
        
        // 找到並刪除指定的興趣
        for (UserInterest interest : interests) {
            if (interest.getInterestName().equals(interestName)) {
                userInterestRepository.delete(interest);
                return true;
            }
        }
        
        return false; // 興趣不存在
    }
    
    /**
     * @brief 清空用戶的所有興趣
     * @param userId 用戶ID
     */
    @Transactional
    public void clearUserInterests(Long userId) {
        userInterestRepository.deleteByUserId(userId);
    }
    
    /**
     * @brief 批量設定用戶興趣
     * @param userId 用戶ID
     * @param interestNames 興趣名稱列表
     */
    @Transactional
    public void setUserInterests(Long userId, List<String> interestNames) {
        // 清空現有興趣
        clearUserInterests(userId);
        
        // 新增新的興趣
        for (String interestName : interestNames) {
            if (interestName != null && !interestName.trim().isEmpty()) {
                UserInterest userInterest = new UserInterest(userId, interestName.trim());
                userInterestRepository.save(userInterest);
            }
        }
    }
}