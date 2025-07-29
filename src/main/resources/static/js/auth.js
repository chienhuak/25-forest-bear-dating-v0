// 認證相關功能
class AuthManager {
    constructor() {
        console.log('auth.js：AuthManager構造函數開始執行');
        this.baseUrl = 'http://localhost:9000/api/users';
        this.currentUser = null;
        this.loadCurrentUser();
        console.log('auth.js：AuthManager構造函數執行完成');
    }

    // 從 localStorage 載入當前用戶
    loadCurrentUser() {
        console.log('auth.js：開始載入用戶資料');
        const userStr = localStorage.getItem('currentUser');
        const token = localStorage.getItem('authToken');
        console.log('auth.js：localStorage中的原始資料:', userStr);
        console.log('auth.js：localStorage中的token:', token ? '存在' : '不存在');
        
        if (userStr && token) {
            try {
                this.currentUser = JSON.parse(userStr);
                console.log('auth.js：用戶資料解析成功:', this.currentUser);
            } catch (e) {
                console.error('auth.js：解析用戶資料失敗:', e);
                this.clearCurrentUser();
            }
        } else {
            console.log('auth.js：localStorage中沒有完整的用戶資料或token，清除資料');
            this.clearCurrentUser();
        }
    }

    // 儲存當前用戶和 token 到 localStorage
    saveCurrentUser(user, token) {
        console.log('auth.js：保存用戶資料到localStorage:', user);
        console.log('auth.js：保存 JWT token:', token);
        this.currentUser = user;
        localStorage.setItem('currentUser', JSON.stringify(user));
        localStorage.setItem('authToken', token);
        console.log('auth.js：用戶資料已保存，localStorage內容:', localStorage.getItem('currentUser'));
    }

    // 清除當前用戶和 token
    clearCurrentUser() {
        console.log('auth.js：清除用戶資料和 token');
        this.currentUser = null;
        localStorage.removeItem('currentUser');
        localStorage.removeItem('authToken');
    }

    // 檢查是否已登入（僅檢查localStorage）

    isLoggedIn() {
        const result = this.currentUser !== null;
        console.log('auth.js：isLoggedIn檢查結果:', result, '當前用戶:', this.currentUser);
        return result;
    }

    // 驗證 JWT token 是否有效
    async validateToken() {
        try {
            const token = localStorage.getItem('authToken');
            
            if (!token) {
                console.log('沒有找到 JWT token');
                return false;
            }
            
            // 檢查是否已經驗證過（避免重複驗證）
            const lastValidation = localStorage.getItem('lastTokenValidation');
            const now = Date.now();
            
            // 如果上次驗證時間在5分鐘內，直接返回true
            if (lastValidation && (now - parseInt(lastValidation)) < 5 * 60 * 1000) {
                console.log('JWT token 在5分鐘內已驗證過，跳過重複驗證');
                return true;
            }
            
            console.log('開始驗證 JWT token...');
            console.log('localStorage 中的 token:', token);
            
            const response = await fetch(`${this.baseUrl}/validate-token`, {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });
            
            console.log('JWT Token 驗證回應狀態:', response.status);
            
            if (response.ok) {
                const result = await response.json();
                console.log('JWT Token 驗證結果:', result);
                if (result.success && result.user) {
                    // 更新localStorage中的用戶資料（保持原有 token）
                    this.saveCurrentUser(result.user, token);
                    // 記錄驗證時間
                    localStorage.setItem('lastTokenValidation', now.toString());
                    console.log('JWT Token 驗證成功');
                    return true;
                }
            } else {
                const errorText = await response.text();
                console.log('JWT Token 驗證失敗:', response.status, errorText);
            }
            
            // token無效，清除localStorage
            this.clearCurrentUser();
            console.log('JWT Token 無效，已清除localStorage');
            return false;
        } catch (error) {
            console.error('JWT Token 驗證錯誤:', error);
            return false;
        }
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
                console.log('auth.js：註冊成功，保存用戶資料:', result.user);
                console.log('auth.js：收到 JWT token:', result.token);
                this.saveCurrentUser(result.user, result.token);
                return { success: true, user: result.user, token: result.token };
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
        console.log('auth.js：開始登入，用戶名:', username);
        try {
            const response = await fetch(`${this.baseUrl}/login`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ username, password })
            });

            console.log('auth.js：登入請求回應狀態:', response.status);
            const result = await response.json();
            console.log('auth.js：登入回應結果:', result);
            
            if (result.success) {
                console.log('auth.js：登入成功，保存用戶資料:', result.user);
                console.log('auth.js：收到 JWT token:', result.token);
                
                this.saveCurrentUser(result.user, result.token);
                return { success: true, user: result.user, token: result.token };
            } else {
                console.log('auth.js：登入失敗，錯誤訊息:', result.message);
                return { success: false, message: result.message };
            }
        } catch (error) {
            console.error('auth.js：登入錯誤:', error);
            return { success: false, message: '網路錯誤，請檢查網路連接' };
        }
    }

    // 用戶登出
    async logout() {
        try {
            await fetch(`${this.baseUrl}/logout`, { 
                method: 'POST',
                credentials: 'include' // 包含session cookies
            });
        } catch (error) {
            console.error('登出錯誤:', error);
        } finally {
            this.clearCurrentUser();
        }
    }

    // 檢查用戶名是否可用
    async checkUsernameAvailability(username) {
        try {
            const response = await fetch(`${this.baseUrl}/check-username/${username}`, {
                credentials: 'include'
            });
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
                credentials: 'include', // 包含session cookies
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
            const response = await fetch(`${this.baseUrl}/${userId}`, {
                credentials: 'include'
            });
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
console.log('auth.js：AuthManager實例已創建');


// 設置為全域變數供非模組腳本使用
window.authManager = authManager;

// ES6 模組匯出
export { AuthManager, authManager };

