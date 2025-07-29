import { showNotification } from './notifications.js';
import { authManager } from './auth.js';

// 備註：保留原始假資料作為參考，但改用後端API獲取真實用戶資料
// let userProfile = {
//   name: "小熊",
//   location: "台北市", 
//   photo: "https://images.pexels.com/photos/1239291/pexels-photo-1239291.jpeg",
//   bio: "喜歡在森林裡散步，尋找生活中的小確幸 🌲",
//   interests: ["登山", "攝影", "咖啡", "閱讀", "旅行"],
//   preferences: {
//     ageMin: 20,
//     ageMax: 30,
//     maxDistance: 10,
//     genders: ["male", "female"]
//   }
// };
// 備註：userProfile 已改用 ProfileManager 管理，不再匯出
// export { userProfile };

// 用戶資料管理器
class ProfileManager {
    constructor() {
        this.userProfile = null;
        this.authManager = window.authManager; // 使用全域的認證管理器
        this.baseUrl = 'http://localhost:9000/api';
    }

    // 獲取當前用戶資料
    getCurrentUserProfile() {
        console.log("authManager", this.authManager, this.authManager.isLoggedIn());
        if (this.authManager && this.authManager.isLoggedIn()) {
            const user = this.authManager.getCurrentUser();
            
            // 適配後端資料格式到前端顯示格式
            this.userProfile = {
                id: user.id,
                name: user.name,
                username: user.username,
                age: user.age,
                gender: user.gender,
                location: "台北市", // 後端暫無此欄位，使用預設值
                photo: user.photoUrl || "https://images.pexels.com/photos/1239291/pexels-photo-1239291.jpeg",
                bio: user.bio || "還沒有自我介紹",
                lastLoginAt: user.lastLoginAt,
                interests: [], // 將通過 loadUserInterests() 異步載入
                preferences: {
                    ageMin: user.minAge || 18,
                    ageMax: user.maxAge || 99,
                    maxDistance: 10, // 後端暫無此欄位，使用預設值
                    genders: this.convertPreferredGender(user.preferredGender)
                }
            };
            
            return this.userProfile;
        }
        return null;
    }

    // 轉換偏好性別格式
    convertPreferredGender(preferredGender) {
        switch (preferredGender) {
            case '男性':
                return ['male'];
            case '女性': 
                return ['female'];
            case '不限':
            default:
                return ['male', 'female'];
        }
    }

    // 更新用戶資料
    async updateProfile(updateData) {
        if (!this.authManager || !this.authManager.isLoggedIn()) {
            showNotification('請先登入', 'error');
            return false;
        }

        try {
            const result = await this.authManager.updateProfile({
                name: updateData.name,
                age: updateData.age,
                bio: updateData.bio,
                minAge: updateData.preferences?.ageMin,
                maxAge: updateData.preferences?.ageMax,
                preferredGender: this.convertGenderPreference(updateData.preferences?.genders)
            });

            if (result.success) {
                this.userProfile = this.getCurrentUserProfile(); // 重新獲取更新後的資料
                showNotification('個人資料更新成功', 'success');
                return true;
            } else {
                showNotification(`更新失敗: ${result.message}`, 'error');
                return false;
            }
        } catch (error) {
            console.error('更新個人資料錯誤:', error);
            showNotification('更新失敗，請稍後重試', 'error');
            return false;
        }
    }

    // 轉換性別偏好到後端格式
    convertGenderPreference(genders) {
        if (!genders || genders.length === 0) return '不限';
        if (genders.length === 2) return '不限';
        if (genders.includes('male') && !genders.includes('female')) return '男性';
        if (genders.includes('female') && !genders.includes('male')) return '女性';
        return '不限';
    }

    // 獲取用戶興趣
    async loadUserInterests() {
        try {
            const token = localStorage.getItem('authToken');
            if (!token) {
                console.error('沒有找到認證 token');
                return [];
            }

            const response = await fetch(`${this.baseUrl}/interests`, {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${token}`
                },
                credentials: 'include'
            });

            if (response.ok) {
                const result = await response.json();
                if (result.success) {
                    return result.interests || [];
                }
            }
            return [];
        } catch (error) {
            console.error('載入興趣失敗:', error);
            return [];
        }
    }

    // 新增興趣
    async addInterest(interestName) {
        try {
            const token = localStorage.getItem('authToken');
            if (!token) {
                showNotification('請先登入', 'error');
                return false;
            }

            const response = await fetch(`${this.baseUrl}/interests`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                credentials: 'include',
                body: JSON.stringify({ interestName })
            });

            const result = await response.json();
            if (result.success) {
                showNotification(result.message, 'success');
                return true;
            } else {
                showNotification(result.message, 'error');
                return false;
            }
        } catch (error) {
            console.error('新增興趣失敗:', error);
            showNotification('新增興趣失敗，請重試', 'error');
            return false;
        }
    }

    // 刪除興趣
    async removeInterest(interestName) {
        try {
            const token = localStorage.getItem('authToken');
            if (!token) {
                showNotification('請先登入', 'error');
                return false;
            }

            const response = await fetch(`${this.baseUrl}/interests/${encodeURIComponent(interestName)}`, {
                method: 'DELETE',
                headers: {
                    'Authorization': `Bearer ${token}`
                },
                credentials: 'include'
            });

            const result = await response.json();
            if (result.success) {
                showNotification(result.message, 'success');
                return true;
            } else {
                showNotification(result.message, 'error');
                return false;
            }
        } catch (error) {
            console.error('刪除興趣失敗:', error);
            showNotification('刪除興趣失敗，請重試', 'error');
            return false;
        }
    }
}

const profileManager = new ProfileManager();

function createProfilePage() {
    // 獲取真實用戶資料
    const userProfile = profileManager.getCurrentUserProfile();
    console.log("userProfile", userProfile);
    if (!userProfile) {
        // 如果沒有登入，重定向到登入頁面
        showNotification('請先登入', 'error');
        window.location.href = '/auth';
        return document.createElement('div');
    }

    const profilePage = document.createElement('main');
    profilePage.className = 'profile-page';
    profilePage.innerHTML = `
        <!-- Profile Header -->
        <div class="profile-header">
            <img src="${userProfile.photo}" alt="Profile Photo" class="profile-avatar" id="profile-avatar">
            <div class="profile-name">${userProfile.name}</div>
            <div class="profile-username">@${userProfile.username}</div>
            <div class="profile-location">
                <span class="location-icon"></span>
                ${userProfile.location}
            </div>
            ${userProfile.lastLoginAt ? `<div class="last-login">最後登入: ${new Date(userProfile.lastLoginAt).toLocaleString('zh-TW')}</div>` : ''}
        </div>

        <!-- Bio Section -->
        <div class="profile-section">
            <div class="section-title">
                <span class="edit-icon"></span>
                自我介紹
            </div>
            <div class="form-group">
                <label class="form-label" for="bio-input">關於我</label>
                <textarea class="form-textarea" id="bio-input" placeholder="寫一些關於自己的介紹...">${userProfile.bio}</textarea>
            </div>
        </div>

        <!-- Interests Section -->
        <div class="profile-section">
            <div class="section-title">
                <span class="heart-icon"></span>
                興趣愛好
            </div>
            <div class="interests-container" id="interests-container">
                <div class="loading-interests">正在載入興趣...</div>
            </div>
            <div class="add-interest-form">
                <input type="text" class="add-interest-input" id="new-interest" placeholder="新增興趣..." maxlength="50">
                <button class="add-interest-btn" id="add-interest-btn">新增</button>
            </div>
        </div>

    <!-- Preferences Section -->
    <div class="profile-section">
      <div class="section-title">
        <span class="settings-icon"></span>
        配對設定
      </div>
      
      <div class="preferences-grid">
        <div class="form-group">
          <label class="form-label">年齡範圍</label>
          <div class="range-group">
            <div class="dual-range-container">
              <div class="dual-range-track"></div>
              <div class="dual-range-fill" id="age-range-fill"></div>
              <input type="range" class="dual-range-input" id="age-min" min="16" max="110" value="${userProfile.preferences.ageMin}">
              <input type="range" class="dual-range-input" id="age-max" min="16" max="110" value="${userProfile.preferences.ageMax}">
            </div>
            <div class="age-range-values">
              <span class="range-value" id="age-min-value">${userProfile.preferences.ageMin}</span>
              <span>-</span>
              <span class="range-value" id="age-max-value">${userProfile.preferences.ageMax}</span>
            </div>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">最大距離 (公里)</label>
          <div class="range-group">
            <input type="range" class="range-input" id="max-distance" min="1" max="50" value="${userProfile.preferences.maxDistance}">
            <span class="range-value" id="distance-value">${userProfile.preferences.maxDistance}</span>
          </div>
        </div>
      </div>

      <div class="form-group">
        <label class="form-label">性別偏好</label>
        <div class="checkbox-group">
          <div class="checkbox-item">
            <input type="checkbox" id="gender-male" value="male" ${userProfile.preferences.genders.includes('male') ? 'checked' : ''}>
            <label for="gender-male">男性</label>
          </div>
          <div class="checkbox-item">
            <input type="checkbox" id="gender-female" value="female" ${userProfile.preferences.genders.includes('female') ? 'checked' : ''}>
            <label for="gender-female">女性</label>
          </div>
        </div>
      </div>
    </div>

    <button class="save-button" id="save-profile">儲存設定</button>
  `;

  return profilePage;
}

function updateRangeValues() {
  const ageMinSlider = document.getElementById('age-min');
  const ageMaxSlider = document.getElementById('age-max');
  const distanceSlider = document.getElementById('max-distance');
  const ageFill = document.getElementById('age-range-fill');
  
  const ageMinValue = document.getElementById('age-min-value');
  const ageMaxValue = document.getElementById('age-max-value');
  const distanceValue = document.getElementById('distance-value');

  // 檢查所有必要的DOM元素是否存在
  if (!ageMinSlider || !ageMaxSlider || !distanceSlider || !ageFill || 
      !ageMinValue || !ageMaxValue || !distanceValue) {
    console.error('範圍控制項DOM元素未找到，延遲執行');
    setTimeout(updateRangeValues, 100); // 延遲100ms後重試
    return;
  }

  function updateAgeFill() {
    const min = parseInt(ageMinSlider.value);
    const max = parseInt(ageMaxSlider.value);
    const minPercent = ((min - 16) / (110 - 16)) * 100;
    const maxPercent = ((max - 16) / (110 - 16)) * 100;
    
    ageFill.style.left = minPercent + '%';
    ageFill.style.width = (maxPercent - minPercent) + '%';
  }

  ageMinSlider.addEventListener('input', () => {
    const minAge = parseInt(ageMinSlider.value);
    const maxAge = parseInt(ageMaxSlider.value);
    
    if (minAge >= maxAge) {
      ageMaxSlider.value = minAge + 1;
      ageMaxValue.textContent = minAge + 1;
    }
    
    ageMinValue.textContent = minAge;
    updateAgeFill();
  });

  ageMaxSlider.addEventListener('input', () => {
    const minAge = parseInt(ageMinSlider.value);
    const maxAge = parseInt(ageMaxSlider.value);
    
    if (maxAge <= minAge) {
      ageMinSlider.value = maxAge - 1;
      ageMinValue.textContent = maxAge - 1;
    }
    
    ageMaxValue.textContent = maxAge;
    updateAgeFill();
  });

  distanceSlider.addEventListener('input', () => {
    distanceValue.textContent = distanceSlider.value;
  });

  // Initialize the fill on page load
  updateAgeFill();
}

// 處理興趣相關的UI互動
async function handleInterests() {
    const interestsContainer = document.getElementById('interests-container');
    const newInterestInput = document.getElementById('new-interest');
    const addInterestBtn = document.getElementById('add-interest-btn');

    // 載入用戶興趣
    await loadAndDisplayInterests();

    // 刪除興趣事件監聽
    interestsContainer.addEventListener('click', async (e) => {
        if (e.target.classList.contains('remove-interest')) {
            const interest = e.target.dataset.interest;
            const success = await profileManager.removeInterest(interest);
            if (success) {
                e.target.parentElement.remove();
                // 如果沒有興趣了，顯示提示
                const remainingTags = interestsContainer.querySelectorAll('.interest-tag');
                if (remainingTags.length === 0) {
                    interestsContainer.innerHTML = '<div class="no-interests">還沒有添加任何興趣</div>';
                }
            }
        }
    });

    // 新增興趣功能
    const addInterest = async () => {
        const newInterest = newInterestInput.value.trim();
        if (!newInterest) {
            showNotification('請輸入興趣名稱', 'error');
            return;
        }

        // 檢查是否已存在
        const existingTags = Array.from(interestsContainer.querySelectorAll('.interest-tag'));
        const existingInterests = existingTags.map(tag => tag.textContent.trim().replace('×', ''));
        if (existingInterests.includes(newInterest)) {
            showNotification('此興趣已存在', 'error');
            return;
        }

        const success = await profileManager.addInterest(newInterest);
        if (success) {
            // 移除"沒有興趣"提示
            const noInterestsDiv = interestsContainer.querySelector('.no-interests');
            if (noInterestsDiv) {
                noInterestsDiv.remove();
            }

            // 添加新的興趣標籤
            const interestTag = document.createElement('div');
            interestTag.className = 'interest-tag';
            interestTag.innerHTML = `
                ${newInterest}
                <button class="remove-interest" data-interest="${newInterest}">×</button>
            `;
            interestsContainer.appendChild(interestTag);
            newInterestInput.value = '';
        }
    };

    addInterestBtn.addEventListener('click', addInterest);
    newInterestInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            addInterest();
        }
    });
}

// 載入並顯示用戶興趣
async function loadAndDisplayInterests() {
    const interestsContainer = document.getElementById('interests-container');
    
    try {
        const interests = await profileManager.loadUserInterests();
        
        if (interests.length === 0) {
            interestsContainer.innerHTML = '<div class="no-interests">還沒有添加任何興趣</div>';
        } else {
            interestsContainer.innerHTML = interests.map(interest => `
                <div class="interest-tag">
                    ${interest}
                    <button class="remove-interest" data-interest="${interest}">×</button>
                </div>
            `).join('');
        }
    } catch (error) {
        console.error('載入興趣失敗:', error);
        interestsContainer.innerHTML = '<div class="no-interests">載入興趣失敗，請重新整理頁面</div>';
    }
}

function handleProfileSave() {
    const saveButton = document.getElementById('save-profile');
    
    saveButton.addEventListener('click', async () => {
        const currentProfile = profileManager.getCurrentUserProfile();
        if (!currentProfile) {
            showNotification('請先登入', 'error');
            return;
        }

        // 收集表單資料
        const updateData = {
            name: currentProfile.name, // 姓名暫時不允許修改
            age: currentProfile.age,   // 年齡暫時不允許修改
            bio: document.getElementById('bio-input').value,
            preferences: {
                ageMin: parseInt(document.getElementById('age-min').value),
                ageMax: parseInt(document.getElementById('age-max').value),
                maxDistance: parseInt(document.getElementById('max-distance').value),
                genders: Array.from(document.querySelectorAll('input[type="checkbox"][id^="gender-"]:checked'))
                    .map(cb => cb.value)
            }
        };

        // 顯示儲存中狀態
        saveButton.disabled = true;
        saveButton.textContent = '儲存中...';

        // 調用後端API更新
        const success = await profileManager.updateProfile(updateData);

        // 恢復按鈕狀態
        saveButton.disabled = false;
        saveButton.textContent = '儲存個人資料';

        if (success) {
            // 重新載入頁面以顯示最新資料
            setTimeout(() => {
                location.reload();
            }, 1000);
        }
    });
}

function handleAvatarClick() {
  const avatar = document.getElementById('profile-avatar');
  
  avatar.addEventListener('click', () => {
    // Simulate photo upload
    const photos = [
      "https://images.pexels.com/photos/1239291/pexels-photo-1239291.jpeg",
      "https://images.pexels.com/photos/774909/pexels-photo-774909.jpeg",
      "https://images.pexels.com/photos/220453/pexels-photo-220453.jpeg",
      "https://images.pexels.com/photos/1222271/pexels-photo-1222271.jpeg"
    ];
    
    const currentIndex = photos.indexOf(userProfile.photo);
    const nextIndex = (currentIndex + 1) % photos.length;
    
    userProfile.photo = photos[nextIndex];
    avatar.src = userProfile.photo;
    
    showNotification('頭像已更新！');
  });
}

function initializeProfilePage() {
  // Load saved profile from localStorage
  const savedProfile = localStorage.getItem('userProfile');
  if (savedProfile) {
    userProfile = { ...userProfile, ...JSON.parse(savedProfile) };
  }

  const profilePage = createProfilePage();
  document.querySelector('#app').appendChild(profilePage);

  // Initialize event listeners
  updateRangeValues();
  handleInterests();
  handleProfileSave();
  handleAvatarClick();

  // Add navigation handling
  document.querySelectorAll('.nav-links button').forEach(button => {
    button.addEventListener('click', () => {
      const page = button.dataset.page;
      document.querySelectorAll('.nav-links button').forEach(btn => {
        btn.classList.toggle('active', btn === button);
      });
      
      document.getElementById('home-page').style.display = page === 'home' ? 'block' : 'none';
      document.querySelector('.chat-page').style.display = page === 'messages' ? 'flex' : 'none';
      profilePage.style.display = page === 'profile' ? 'block' : 'none';
    });
  });
}

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', initializeProfilePage);


