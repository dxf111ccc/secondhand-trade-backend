// 商品相关逻辑
const categories = ['全部', '手机', '电脑', '书籍', '服饰', '数码', '家电'];
let currentCategory = '全部';
let currentPage = 1;
const pageSize = 12;

const categoryIcons = {
    '手机': '📱', '电脑': '💻', '书籍': '📚', '服饰': '👕', '数码': '🎧', '家电': '🏠', '全部': '🏷️'
};

async function loadProductList(category, keyword, page) {
    currentCategory = category || currentCategory;
    currentPage = page || 1;
    const keywordVal = keyword !== undefined ? keyword : (document.getElementById('searchInput')?.value || '');

    try {
        const params = { page: currentPage, size: pageSize };
        if (currentCategory !== '全部') params.category = currentCategory;
        if (keywordVal) params.keyword = keywordVal;

        const result = await ProductAPI.list(params);
        renderProductGrid(result.data.list);
        renderPagination(result.data.total, result.data.page, result.data.size);
        updateCategoryButtons();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function renderCategoryFilter() {
    const filterBar = document.getElementById('categoryFilter');
    if (!filterBar) return;
    filterBar.innerHTML = categories.map(cat =>
        `<button class="category-btn ${cat === currentCategory ? 'active' : ''}" onclick="loadProductList('${cat}')">${categoryIcons[cat] || ''} ${cat}</button>`
    ).join('') + `
        <div class="search-box">
            <input type="text" id="searchInput" placeholder="搜索商品..." value="" onkeydown="if(event.key==='Enter')loadProductList()">
            <button onclick="loadProductList()">搜索</button>
        </div>
    `;
}

function updateCategoryButtons() {
    document.querySelectorAll('.category-btn').forEach(btn => {
        const cat = btn.textContent.trim().substring(2).trim();
        btn.classList.toggle('active', cat === currentCategory);
    });
}

function renderProductGrid(products) {
    const grid = document.getElementById('productGrid');
    if (!grid) return;
    if (!products || products.length === 0) {
        grid.innerHTML = `<div class="empty-state"><div class="empty-icon">📦</div><p>暂无商品</p></div>`;
        return;
    }
    grid.innerHTML = products.map(p => `
        <div class="product-card" onclick="navigateTo('detail', ${p.id})">
            <div class="card-wrapper">
                <div class="cover">${getCategoryIcon(p.category)}</div>
                ${p.flashSale === 1 ? '<span class="flash-tag">抢购</span>' : ''}
            </div>
            <div class="info">
                <h3 title="${escapeHtml(p.title)}">${escapeHtml(p.title)}</h3>
                <div class="price-row">
                    <span class="price">&yen;${p.price}</span>
                    ${p.originalPrice ? `<span class="original-price">&yen;${p.originalPrice}</span>` : ''}
                </div>
                <div class="meta">
                    <span>${p.category}</span>
                    <span>${p.viewCount || 0}次浏览</span>
                </div>
            </div>
        </div>
    `).join('');
}

function renderPagination(total, page, size) {
    const pag = document.getElementById('pagination');
    if (!pag || total <= size) {
        if (pag) pag.innerHTML = '';
        return;
    }
    const totalPages = Math.ceil(total / size);
    let pages = '';
    for (let i = 1; i <= totalPages; i++) {
        pages += `<button class="btn ${i === page ? 'btn-primary' : 'btn-outline'}" style="padding:4px 12px;font-size:13px;" onclick="loadProductList(null, null, ${i})">${i}</button>`;
    }
    pag.innerHTML = `<div style="display:flex;gap:8px;justify-content:center;margin-top:20px;">${pages}</div>`;
}

async function loadFlashSale() {
    try {
        const result = await ProductAPI.getFlashSale();
        const grid = document.getElementById('flashSaleGrid');
        if (!grid) return;
        if (!result.data || result.data.length === 0) {
            grid.innerHTML = `<div class="empty-state"><p>暂无抢购商品</p></div>`;
            return;
        }
        grid.innerHTML = result.data.map(p => `
            <div class="product-card" onclick="navigateTo('detail', ${p.id})">
                <div class="card-wrapper">
                    <div class="cover">${getCategoryIcon(p.category)}</div>
                    <span class="flash-tag">限时抢购</span>
                </div>
                <div class="info">
                    <h3 title="${escapeHtml(p.title)}">${escapeHtml(p.title)}</h3>
                    <div class="price-row">
                        <span class="price">&yen;${p.price}</span>
                        <span class="original-price">&yen;${p.originalPrice || ''}</span>
                    </div>
                    <div class="meta">
                        <span>库存: ${p.stock}</span>
                    </div>
                </div>
            </div>
        `).join('');
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function loadProductDetail(productId) {
    try {
        const result = await ProductAPI.getDetail(productId);
        const p = result.data;
        const container = document.getElementById('productDetail');
        if (!container) return;
        container.innerHTML = `
            <div class="product-detail">
                <div class="detail-top">
                    <div class="detail-cover">${getCategoryIcon(p.category)}</div>
                    <div class="detail-info">
                        <h1>${escapeHtml(p.title)}</h1>
                        <div class="detail-price">&yen;${p.price}</div>
                        ${p.originalPrice ? `<div class="detail-original-price">原价: &yen;${p.originalPrice}</div>` : ''}
                        <div class="detail-meta">
                            <div>分类: ${p.category}</div>
                            <div>库存: ${p.stock}</div>
                            <div>浏览: ${p.viewCount || 0}次</div>
                            <div>状态: ${getStatusLabel(p.status)}</div>
                            ${p.flashSale === 1 ? '<div style="color:#ff4d4f;font-weight:bold;">限时抢购商品</div>' : ''}
                        </div>
                        <div class="action-bar">
                            <button class="btn btn-primary" onclick="handleBuy(${p.id})">立即购买</button>
                            <button class="btn btn-outline" onclick="handleAddFavorite(${p.id})">加入收藏</button>
                        </div>
                    </div>
                </div>
                <div class="detail-desc">
                    <h3 style="margin-bottom:12px;">商品描述</h3>
                    <p>${escapeHtml(p.description || '暂无描述')}</p>
                </div>
            </div>
        `;
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function handleBuy(productId) {
    if (!isLoggedIn()) {
        showLoginModal();
        return;
    }
    try {
        await OrderAPI.create(productId, 1);
        showToast('下单成功', 'success');
        navigateTo('orders');
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function getCategoryIcon(category) {
    return categoryIcons[category] || '📦';
}

function getStatusLabel(status) {
    const map = { 'ON_SALE': '在售', 'OFF_SALE': '已下架', 'DELETED': '已删除' };
    return map[status] || status;
}

// 发布商品
async function handlePublishProduct() {
    const title = document.getElementById('pubTitle').value.trim();
    const description = document.getElementById('pubDesc').value.trim();
    const price = parseFloat(document.getElementById('pubPrice').value);
    const originalPrice = parseFloat(document.getElementById('pubOriginalPrice').value) || null;
    const category = document.getElementById('pubCategory').value;
    const stock = parseInt(document.getElementById('pubStock').value) || 1;

    if (!title || !price || !category) {
        showToast('请填写必填信息', 'error');
        return;
    }

    try {
        await ProductAPI.add({
            title, description, price, originalPrice, category, stock
        });
        showToast('商品发布成功', 'success');
        navigateTo('home');
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function showPublishForm() {
    const container = document.getElementById('publishSection');
    if (!container) return;
    container.innerHTML = `
        <h2 class="page-title">发布商品</h2>
        <div class="publish-form">
            <div class="form-group">
                <label>商品标题 *</label>
                <input type="text" id="pubTitle" placeholder="请输入商品标题">
            </div>
            <div class="form-group">
                <label>商品描述</label>
                <textarea id="pubDesc" placeholder="请输入商品描述"></textarea>
            </div>
            <div class="form-group">
                <label>售价 *</label>
                <input type="number" id="pubPrice" placeholder="请输入售价" step="0.01">
            </div>
            <div class="form-group">
                <label>原价</label>
                <input type="number" id="pubOriginalPrice" placeholder="请输入原价 (可选)" step="0.01">
            </div>
            <div class="form-group">
                <label>分类 *</label>
                <select id="pubCategory">
                    <option value="">请选择分类</option>
                    <option value="手机">手机</option>
                    <option value="电脑">电脑</option>
                    <option value="书籍">书籍</option>
                    <option value="服饰">服饰</option>
                    <option value="数码">数码</option>
                    <option value="家电">家电</option>
                </select>
            </div>
            <div class="form-group">
                <label>库存数量</label>
                <input type="number" id="pubStock" value="1" min="1">
            </div>
            <button class="btn btn-primary" onclick="handlePublishProduct()" style="width:100%;margin-top:12px;">发布商品</button>
        </div>
    `;
}
