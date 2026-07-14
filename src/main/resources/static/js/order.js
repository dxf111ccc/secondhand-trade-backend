// 订单相关逻辑

async function loadOrders() {
    if (!isLoggedIn()) {
        showLoginModal();
        return;
    }
    try {
        const result = await OrderAPI.list();
        const container = document.getElementById('orderList');
        if (!container) return;
        if (!result.data || result.data.length === 0) {
            container.innerHTML = `<div class="empty-state"><div class="empty-icon">📋</div><p>暂无订单</p></div>`;
            return;
        }
        container.innerHTML = result.data.map(order => `
            <div class="order-card">
                <div class="order-header">
                    <span class="order-no">订单号: ${order.orderNo}</span>
                    <span class="order-status status-${order.status}">${getStatusText(order.status)}</span>
                </div>
                <div class="order-body">
                    <div class="order-product">
                        <h4>${escapeHtml(order.productTitle)}</h4>
                        <div style="color:#999;font-size:13px;">数量: ${order.quantity} &nbsp;|&nbsp; 下单时间: ${order.createTime || ''}</div>
                        <div class="order-price">&yen;${order.totalAmount}</div>
                    </div>
                    <div class="order-actions">
                        ${order.status === 'PENDING' ? `
                            <button class="btn btn-success" onclick="handlePayOrder(${order.id})">支付</button>
                            <button class="btn btn-danger" onclick="handleCancelOrder(${order.id})">取消</button>
                        ` : ''}
                        ${order.status === 'PAID' ? `<button class="btn btn-outline" disabled>已支付</button>` : ''}
                        ${order.status === 'CANCELLED' ? `<button class="btn btn-outline" disabled>已取消</button>` : ''}
                        ${order.status === 'COMPLETED' ? `<button class="btn btn-outline" disabled>已完成</button>` : ''}
                    </div>
                </div>
            </div>
        `).join('');
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function handlePayOrder(orderId) {
    try {
        await OrderAPI.pay(orderId);
        showToast('支付成功', 'success');
        loadOrders();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function handleCancelOrder(orderId) {
    if (!confirm('确定要取消此订单吗？')) return;
    try {
        await OrderAPI.cancel(orderId);
        showToast('订单已取消', 'success');
        loadOrders();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

function getStatusText(status) {
    const map = {
        'PENDING': '待支付',
        'PAID': '已支付',
        'CANCELLED': '已取消',
        'COMPLETED': '已完成'
    };
    return map[status] || status;
}
