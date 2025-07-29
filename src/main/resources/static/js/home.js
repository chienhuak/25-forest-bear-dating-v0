// 備註：保留原始假資料作為參考，但改用後端API獲取真實資料
// import { dailyMatches } from './data.js';
import { showNotification } from './notifications.js';

// 配對API管理器
class MatchManager {
    constructor() {
        this.baseUrl = 'http://localhost:9000/api';
    }

    // 獲取每日推薦候選人
    async getDailyMatches() {
        try {
            const token = localStorage.getItem('authToken');
            const response = await fetch(`${this.baseUrl}/daily_matches`, {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });
            
            if (response.ok) {
                return await response.json();
            } else if (response.status === 401) {
                showNotification('登入已過期，請重新整理頁面', 'error');
                return [];
            } else if (response.status === 429) {
                showNotification('今日配對額度已用完', 'info');
                return [];
            } else {
                const errorText = await response.text();
                showNotification(`獲取推薦失敗: ${errorText}`, 'error');
                return [];
            }
        } catch (error) {
            console.error('獲取每日推薦錯誤:', error);
            showNotification('網路錯誤，請檢查連接', 'error');
            return [];
        }
    }

    // 處理滑動操作
    async swipeAction(targetUserId, isLike) {
        try {
            const token = localStorage.getItem('authToken');
            const response = await fetch(`${this.baseUrl}/swipe_action`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({
                    targetUserId: targetUserId,
                    isLike: isLike
                })
            });

            if (response.ok) {
                return await response.json();
            } else {
                const errorText = await response.text();
                console.error('滑動操作失敗:', errorText);
                return { isMatched: false, message: '操作失敗' };
            }
        } catch (error) {
            console.error('滑動操作錯誤:', error);
            return { isMatched: false, message: '網路錯誤' };
        }
    }
}

const matchManager = new MatchManager();

function createMatchCard(match) {
    const card = document.createElement('div');
    card.className = 'match-card';
    
    // 適配後端資料格式：userId, name, age, gender, bio, photoUrl
    const photoUrl = match.photoUrl || 'https://via.placeholder.com/300x400?text=No+Photo';
    
    card.innerHTML = `
        <img src="${photoUrl}" alt="${match.name}'s photo" onerror="this.src='https://via.placeholder.com/300x400?text=No+Photo'">
        <div class="match-info">
            <div class="match-header">
                <span class="match-name">${match.name}</span>
                <span class="match-age">${match.age}</span>
                <span class="match-gender">${match.gender}</span>
            </div>
            <p class="match-bio">${match.bio || '這個人很神秘，還沒有自我介紹'}</p>
            <div class="match-actions">
                <button class="match-button like-button" data-id="${match.userId}">❤️ 喜歡</button>
                <button class="match-button skip-button" data-id="${match.userId}">❌ 略過</button>
            </div>
        </div>
    `;
    return card;
}

// 備註：保留原始的模擬配對邏輯作為參考
// function handleMatch(matchId) {
//   // Simulate match success with 30% probability
//   if (Math.random() < 0.3) {
//     setTimeout(() => {
//       showNotification(`🎉 你與 ${dailyMatches.find(m => m.id === matchId).name} 配對成功！`);
//     }, 1000);
//   }
// }

// 新的配對處理函數，使用後端API
async function handleSwipeAction(targetUserId, isLike, targetName) {
    const result = await matchManager.swipeAction(targetUserId, isLike);
    
    if (result.isMatched) {
        setTimeout(() => {
            showNotification(`🎉 你與 ${targetName} 配對成功！`, 'success');
        }, 1000);
    } else if (isLike) {
        showNotification(`已記錄您對 ${targetName} 的喜好`, 'info');
    }
    
    return result;
}

async function initializeHomePage() {
    const container = document.getElementById('matches-container');
    
    // 等待一下確保authManager已經初始化並完成session驗證
    if (!window.authManager) {
        setTimeout(initializeHomePage, 100);
        return;
    }
    
    // 清空現有內容並顯示載入狀態
    container.innerHTML = '<div class="loading">正在載入每日推薦...</div>';
    
    // 從後端API獲取配對推薦
    const matches = await matchManager.getDailyMatches();
    
    // 清空載入狀態
    container.innerHTML = '';
    
    if (matches.length === 0) {
        container.innerHTML = '<div class="no-matches">沒有配對可以顯示</div>';
        return;
    }

    // 創建配對卡片
    matches.forEach(match => {
        const card = createMatchCard(match);
        container.appendChild(card);
    });

    // 添加按鈕事件監聽器
    container.addEventListener('click', async (e) => {
        if (!e.target.classList.contains('match-button')) return;
        
        const targetUserId = parseInt(e.target.dataset.id);
        const card = e.target.closest('.match-card');
        const targetName = card.querySelector('.match-name').textContent;
        
        // 禁用按鈕避免重複點擊
        const buttons = card.querySelectorAll('.match-button');
        buttons.forEach(btn => btn.disabled = true);
        
        if (e.target.classList.contains('like-button')) {
            await handleSwipeAction(targetUserId, true, targetName);
        } else {
            await handleSwipeAction(targetUserId, false, targetName);
        }
        
        // 動畫移除卡片
        card.style.transform = 'scale(0.8)';
        card.style.opacity = '0';
        setTimeout(() => card.remove(), 300);
    });
}

// 將函數設為全局可訪問
window.initializeHomePage = initializeHomePage;

// 不再自動初始化，等待index.html完成session驗證後手動呼叫
// document.addEventListener('DOMContentLoaded', initializeHomePage);