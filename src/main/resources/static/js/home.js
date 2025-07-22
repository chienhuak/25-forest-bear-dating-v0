import { dailyMatches } from './data.js';
import { showNotification } from './notifications.js';

function createMatchCard(match) {
  const card = document.createElement('div');
  card.className = 'match-card';
  card.innerHTML = `
    <img src="${match.photo}" alt="${match.name}'s photo">
    <div class="match-info">
      <div class="match-header">
        <span class="match-name">${match.name}</span>
        <span class="match-age">${match.age}</span>
      </div>
      <p class="match-bio">${match.bio}</p>
      <div class="match-actions">
        <button class="match-button like-button" data-id="${match.id}">❤️ 喜歡</button>
        <button class="match-button skip-button" data-id="${match.id}">❌ 略過</button>
      </div>
    </div>
  `;
  return card;
}

function handleMatch(matchId) {
  // Simulate match success with 30% probability
  if (Math.random() < 0.3) {
    setTimeout(() => {
      showNotification(`🎉 你與 ${dailyMatches.find(m => m.id === matchId).name} 配對成功！`);
    }, 1000);
  }
}

function initializeHomePage() {
  const container = document.getElementById('matches-container');
  
  // 清空現有內容
  container.innerHTML = '';
  
  // 立即載入配對卡片
  if (dailyMatches.length === 0) {
    container.innerHTML = '<div class="no-matches">今日配對額度已用完</div>';
    return;
  }

  dailyMatches.forEach(match => {
    const card = createMatchCard(match);
    container.appendChild(card);
  });

  // Add event listeners for buttons
  container.addEventListener('click', (e) => {
    if (!e.target.classList.contains('match-button')) return;
    
    const matchId = parseInt(e.target.dataset.id);
    const card = e.target.closest('.match-card');
    
    if (e.target.classList.contains('like-button')) {
      handleMatch(matchId);
    }
    
    // Animate and remove card
    card.style.transform = 'scale(0.8)';
    card.style.opacity = '0';
    setTimeout(() => card.remove(), 300);
  });
}

// 將函數設為全局可訪問
window.initializeHomePage = initializeHomePage;

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', initializeHomePage);