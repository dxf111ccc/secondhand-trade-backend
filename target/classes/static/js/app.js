// 主应用逻辑和路由
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 3000);
}

// 简易 SPA 路由
function navigateTo(page, param) {
    const content = document.getElementById('mainContent');
    if (!content) return;

    // 清除所有 section
    content.querySelectorAll('.page-section').forEach(s => s.style.display = 'none');

    switch (page) {
        case 'home':
            document.getElementById('homeSection').style.display = 'block';
            document.getElementById('flashSection').style.display = 'block';
            loadProductList('全部');
            loadFlashSale();
            break;
        case 'detail':
            document.getElementById('detailSection').style.display = 'block';
            if (param) loadProductDetail(param);
            break;
        case 'publish':
            if (!isLoggedIn()) {
                showLoginModal();
                return;
            }
            document.getElementById('publishSection').style.display = 'block';
            showPublishForm();
            break;
        case 'orders':
            if (!isLoggedIn()) {
                showLoginModal();
                return;
            }
            document.getElementById('ordersSection').style.display = 'block';
            loadOrders();
            break;
        case 'favorites':
            if (!isLoggedIn()) {
                showLoginModal();
                return;
            }
            document.getElementById('favoritesSection').style.display = 'block';
            loadFavorites();
            break;
        default:
            navigateTo('home');
    }
    window.scrollTo(0, 0);
}

// 初始化
document.addEventListener('DOMContentLoaded', () => {
    updateNavbar();
    navigateTo('home');
});
