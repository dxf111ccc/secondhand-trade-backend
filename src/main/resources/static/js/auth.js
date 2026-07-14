// 认证相关逻辑
function isLoggedIn() {
    return !!localStorage.getItem('token');
}

function getUsername() {
    return localStorage.getItem('username') || '';
}

function getUserRole() {
    return localStorage.getItem('userRole') || '';
}

function showLoginModal() {
    const modal = document.getElementById('authModal');
    if (modal) {
        document.getElementById('loginForm').style.display = 'block';
        document.getElementById('registerForm').style.display = 'none';
        modal.style.display = 'flex';
    }
}

function showRegisterModal() {
    const modal = document.getElementById('authModal');
    if (modal) {
        document.getElementById('loginForm').style.display = 'none';
        document.getElementById('registerForm').style.display = 'block';
        modal.style.display = 'flex';
    }
}

function hideAuthModal() {
    const modal = document.getElementById('authModal');
    if (modal) {
        modal.style.display = 'none';
    }
}

async function handleLogin() {
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value.trim();
    if (!username || !password) {
        showToast('请输入用户名和密码', 'error');
        return;
    }
    try {
        const result = await AuthAPI.login(username, password);
        localStorage.setItem('token', result.data.token);
        // 从 token 解析角色和用户名 (简化处理)
        localStorage.setItem('username', username);
        localStorage.setItem('userRole', username.startsWith('seller') ? 'SELLER' : 'BUYER');
        hideAuthModal();
        showToast('登录成功', 'success');
        updateNavbar();
        navigateTo('home');
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function handleRegister() {
    const username = document.getElementById('regUsername').value.trim();
    const password = document.getElementById('regPassword').value.trim();
    const role = document.getElementById('regRole').value;
    if (!username || !password) {
        showToast('请输入用户名和密码', 'error');
        return;
    }
    try {
        await AuthAPI.register(username, password, role);
        showToast('注册成功，请登录', 'success');
        showLoginModal();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function handleLogout() {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    localStorage.removeItem('userRole');
    showToast('已退出登录', 'info');
    updateNavbar();
    navigateTo('home');
}

function updateNavbar() {
    const authSection = document.getElementById('authSection');
    if (!authSection) return;
    if (isLoggedIn()) {
        const role = getUserRole();
        const roleText = role === 'SELLER' ? ' (商家)' : '';
        authSection.innerHTML = `
            <span class="user-info">${getUsername()}${roleText}</span>
            <a onclick="navigateTo('orders')">我的订单</a>
            <a onclick="navigateTo('favorites')">我的收藏</a>
            <a onclick="handleLogout()">退出</a>
        `;
    } else {
        authSection.innerHTML = `
            <a onclick="showLoginModal()">登录</a>
            <a onclick="showRegisterModal()">注册</a>
        `;
    }
}

// 初始化事件绑定
document.addEventListener('DOMContentLoaded', () => {
    const loginBtn = document.getElementById('loginBtn');
    if (loginBtn) loginBtn.addEventListener('click', handleLogin);

    const regBtn = document.getElementById('registerBtn');
    if (regBtn) regBtn.addEventListener('click', handleRegister);

    const modal = document.getElementById('authModal');
    if (modal) {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) hideAuthModal();
        });
    }

    // 登录表单回车
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('keydown', (e) => {
            if (e.key === 'Enter') handleLogin();
        });
    }

    // 注册表单回车
    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('keydown', (e) => {
            if (e.key === 'Enter') handleRegister();
        });
    }
});
