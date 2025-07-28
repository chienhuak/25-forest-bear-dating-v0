import { showNotification } from './notifications.js';

// User profile data
let userProfile = {
  name: "小熊",
  location: "台北市",
  photo: "https://images.pexels.com/photos/1239291/pexels-photo-1239291.jpeg",
  bio: "喜歡在森林裡散步，尋找生活中的小確幸 🌲",
  interests: ["登山", "攝影", "咖啡", "閱讀", "旅行"],
  preferences: {
    ageMin: 20,
    ageMax: 30,
    maxDistance: 10,
    genders: ["male", "female"]
  }
};

function createProfilePage() {
  const profilePage = document.createElement('main');
  profilePage.className = 'profile-page';
  profilePage.innerHTML = `
    <!-- Profile Header -->
    <div class="profile-header">
      <img src="${userProfile.photo}" alt="Profile Photo" class="profile-avatar" id="profile-avatar">
      <div class="profile-name">${userProfile.name}</div>
      <div class="profile-location">
        <span class="location-icon"></span>
        ${userProfile.location}
      </div>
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
        ${userProfile.interests.map(interest => `
          <div class="interest-tag">
            ${interest}
            <button class="remove-interest" data-interest="${interest}">×</button>
          </div>
        `).join('')}
      </div>
      <div class="add-interest-form">
        <input type="text" class="add-interest-input" id="new-interest" placeholder="新增興趣...">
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

function handleInterests() {
  const interestsContainer = document.getElementById('interests-container');
  const newInterestInput = document.getElementById('new-interest');
  const addInterestBtn = document.getElementById('add-interest-btn');

  // Remove interest
  interestsContainer.addEventListener('click', (e) => {
    if (e.target.classList.contains('remove-interest')) {
      const interest = e.target.dataset.interest;
      userProfile.interests = userProfile.interests.filter(i => i !== interest);
      e.target.parentElement.remove();
    }
  });

  // Add interest
  const addInterest = () => {
    const newInterest = newInterestInput.value.trim();
    if (newInterest && !userProfile.interests.includes(newInterest)) {
      userProfile.interests.push(newInterest);
      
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

function handleProfileSave() {
  const saveButton = document.getElementById('save-profile');
  
  saveButton.addEventListener('click', () => {
    // Update bio
    userProfile.bio = document.getElementById('bio-input').value;
    
    // Update preferences
    userProfile.preferences.ageMin = parseInt(document.getElementById('age-min').value);
    userProfile.preferences.ageMax = parseInt(document.getElementById('age-max').value);
    userProfile.preferences.maxDistance = parseInt(document.getElementById('max-distance').value);
    
    // Update gender preferences
    const genderCheckboxes = document.querySelectorAll('input[type="checkbox"][id^="gender-"]');
    userProfile.preferences.genders = Array.from(genderCheckboxes)
      .filter(cb => cb.checked)
      .map(cb => cb.value);
    
    // Save to localStorage
    localStorage.setItem('userProfile', JSON.stringify(userProfile));
    
    showNotification('個人資料已儲存！');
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

export { userProfile };
