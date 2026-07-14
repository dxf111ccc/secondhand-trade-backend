// 收藏相关逻辑

async function loadFavorites() {
    if (!isLoggedIn()) {
        showLoginModal();
        return;
    }
    try {
        const result = await FavoriteAPI.list();
        const container = document.getElementById('favoriteGrid');
        if (!container) return;
        if (!result.data || result.data.length === 0) {
            container.innerHTML = `<div class="empty-state"><div class="empty-icon">❤️</div><p>暂无收藏</p></div>`;
            return;
        }
        container.innerHTML = result.data.map(p => `
            <div class="product-card">
                <div class="card-wrapper">
                    <div class="cover" onclick="navigateTo('detail', ${p.id})">${getCategoryIcon(p.category)}</div>
                </div>
                <div class="info">
                    <h3 title="${escapeHtml(p.title)}" onclick="navigateTo('detail', ${p.id})">${escapeHtml(p.title)}</h3>
                    <div class="price-row">
                        <span class="price">&yen;${p.price}</span>
                    </div>
                    <div class="meta">
                        <span>${p.category}</span>
                    </div>
                    <button class="btn btn-danger" style="width:100%;margin-top:8px;" onclick="handleRemoveFavorite(${p.id})">取消收藏</button>
                </div>
            </div>
        `).join('');
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function handleAddFavorite(productId) {
    if (!isLoggedIn()) {
        showLoginModal();
        return;
    }
    try {
        await FavoriteAPI.add(productId);
        showToast('收藏成功', 'success');
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function handleRemoveFavorite(productId) {
    if (!confirm('确定要取消收藏吗？')) return;
    try {
        await FavoriteAPI.remove(productId);
        showToast('取消收藏成功', 'success');
        loadFavorites();
    } catch (error) {
        showToast(error.message, 'error');
    }
}
