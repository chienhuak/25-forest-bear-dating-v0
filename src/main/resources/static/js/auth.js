// 認證相關功能
class AuthManager {
    constructor() {
        this.baseUrl = 'http://localhost:9000/api/users';
        this.currentUser = null;
        this.loadCurrentUser();
    }

    // 從 localStorage 載入當前用戶
    loadCurrentUser() {
        const userStr = localStorage.getItem('currentUser');
        if (userStr) {
            try {
                this.currentUser = JSON.parse(userStr);
            } catch (e) {
                console.error('解析用戶資料失敗:', e);
                this.clearCurrentUser();
            }
        }
    }

    // 儲存當前用戶到 localStorage
    saveCurrentUser(user) {
        this.currentUser = user;
        localStorage.setItem('currentUser', JSON.stringify(user));
    }

    // 清除當前用戶
    clearCurrentUser() {
        this.currentUser = null;
        localStorage.removeItem('currentUser');
    }

    // 檢查是否已登入
    isLoggedIn() {
        return this.currentUser !== null;
    }

    // 獲取當前用戶
    getCurrentUser() {
        return this.currentUser;
    }

    // 用戶註冊
    async register(userData) {
        try {
            const response = await fetch(`${this.baseUrl}/register`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(userData)
            });

            const result = await response.json();
            
            if (result.success) {
                this.saveCurrentUser(result.user);
                return { success: true, user: result.user };
            } else {
                return { success: false, message: result.message };
            }
        } catch (error) {
            console.error('註冊錯誤:', error);
            return { success: false, message: '網路錯誤，請檢查網路連接' };
        }
    }

    // 用戶登入
    async login(username, password) {
        try {
            const response = await fetch(`${this.baseUrl}/login`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ username, password })
            });

            const result = await response.json();
            
            if (result.success) {
                this.saveCurrentUser(result.user);
                return { success: true, user: result.user };
            } else {
                return { success: false, message: result.message };
            }
        } catch (error) {
            console.error('登入錯誤:', error);
            return { success: false, message: '網路錯誤，請檢查網路連接' };
        }
    }

    // 用戶登出
    async logout() {
        try {
            await fetch(`${this.baseUrl}/logout`, { method: 'POST' });
        } catch (error) {
            console.error('登出錯誤:', error);
        } finally {
            this.clearCurrentUser();
        }
    }

    // 檢查用戶名是否可用
    async checkUsernameAvailability(username) {
        try {
            const response = await fetch(`${this.baseUrl}/check-username/${username}`);
            const result = await response.json();
            return result.available;
        } catch (error) {
            console.error('檢查用戶名錯誤:', error);
            return false;
        }
    }

    // 更新用戶資料
    async updateProfile(userData) {
        if (!this.isLoggedIn()) {
            return { success: false, message: '請先登入' };
        }

        try {
            const response = await fetch(`${this.baseUrl}/${this.currentUser.id}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(userData)
            });

            const result = await response.json();
            
            if (result.success) {
                this.saveCurrentUser(result.user);
                return { success: true, user: result.user };
            } else {
                return { success: false, message: result.message };
            }
        } catch (error) {
            console.error('更新資料錯誤:', error);
            return { success: false, message: '網路錯誤，請檢查網路連接' };
        }
    }

    // 獲取用戶資料
    async getUserProfile(userId) {
        try {
            const response = await fetch(`${this.baseUrl}/${userId}`);
            const result = await response.json();
            
            if (result.success) {
                return { success: true, user: result.user };
            } else {
                return { success: false, message: result.message };
            }
        } catch (error) {
            console.error('獲取用戶資料錯誤:', error);
            return { success: false, message: '網路錯誤，請檢查網路連接' };
        }
    }
}

// 創建全域認證管理器實例
const authManager = new AuthManager();

// 匯出給其他模組使用
if (typeof module !== 'undefined' && module.exports) {
    module.exports = { AuthManager, authManager };
}