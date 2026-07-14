// API 基础配置
const BASE_URL = '/api';

// 通用请求方法
async function request(url, options = {}) {
    const token = localStorage.getItem('token');
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };
    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }
    try {
        const response = await fetch(BASE_URL + url, {
            ...options,
            headers
        });
        const result = await response.json();
        if (result.code !== 200) {
            throw new Error(result.message || '请求失败');
        }
        return result;
    } catch (error) {
        if (error.message === 'token已过期' || error.message === 'token无效' || error.message === '未登录或token缺失') {
            localStorage.removeItem('token');
            localStorage.removeItem('userRole');
            localStorage.removeItem('username');
            if (typeof showLoginModal === 'function') {
                showLoginModal();
            }
        }
        throw error;
    }
}

// ============ 用户相关 API ============
const AuthAPI = {
    login: (username, password) =>
        request('/user/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        }),

    register: (username, password, role) =>
        request('/user/register', {
            method: 'POST',
            body: JSON.stringify({ username, password, role })
        }),

    getProfile: () =>
        request('/user/profile', { method: 'GET' })
};

// ============ 商品相关 API ============
const ProductAPI = {
    list: (params = {}) => {
        const query = new URLSearchParams();
        if (params.category) query.append('category', params.category);
        if (params.keyword) query.append('keyword', params.keyword);
        if (params.status) query.append('status', params.status);
        if (params.flashSale !== undefined) query.append('flashSale', params.flashSale);
        if (params.page) query.append('page', params.page);
        if (params.size) query.append('size', params.size);
        return request('/product/list?' + query.toString(), { method: 'GET' });
    },

    getDetail: (id) =>
        request('/product/' + id, { method: 'GET' }),

    getFlashSale: () =>
        request('/product/flash', { method: 'GET' }),

    add: (product) =>
        request('/product/add', {
            method: 'POST',
            body: JSON.stringify(product)
        }),

    update: (product) =>
        request('/product/update', {
            method: 'PUT',
            body: JSON.stringify(product)
        }),

    delete: (id) =>
        request('/product/' + id, { method: 'DELETE' }),

    onShelf: (id) =>
        request('/product/' + id + '/on-shelf', { method: 'PUT' }),

    offShelf: (id) =>
        request('/product/' + id + '/off-shelf', { method: 'PUT' })
};

// ============ 收藏相关 API ============
const FavoriteAPI = {
    add: (productId) =>
        request('/favorite/add', {
            method: 'POST',
            body: JSON.stringify({ productId })
        }),

    remove: (productId) =>
        request('/favorite/remove', {
            method: 'DELETE',
            body: JSON.stringify({ productId })
        }),

    list: () =>
        request('/favorite/list', { method: 'GET' })
};

// ============ 订单相关 API ============
const OrderAPI = {
    create: (productId, quantity = 1) =>
        request('/order/create', {
            method: 'POST',
            body: JSON.stringify({ productId, quantity })
        }),

    cancel: (orderId) =>
        request('/order/cancel/' + orderId, { method: 'POST' }),

    pay: (orderId) =>
        request('/order/pay/' + orderId, { method: 'POST' }),

    list: () =>
        request('/order/list', { method: 'GET' }),

    getDetail: (orderId) =>
        request('/order/' + orderId, { method: 'GET' })
};
