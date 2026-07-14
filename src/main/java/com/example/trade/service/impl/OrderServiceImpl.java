package com.example.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.trade.common.BusinessException;
import com.example.trade.entity.Product;
import com.example.trade.entity.TradeOrder;
import com.example.trade.mapper.OrderMapper;
import com.example.trade.mapper.ProductMapper;
import com.example.trade.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;

    private final ProductMapper productMapper;

    @Override
    public synchronized TradeOrder createOrder(Long buyerId, Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null || "DELETED".equals(product.getStatus())) {
            throw new BusinessException("商品不存在");
        }
        if (!"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException("商品未上架");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }

        // 扣减库存 (超卖保护: synchronized 模拟分布式锁)
        int remaining = product.getStock() - quantity;
        if (remaining < 0) {
            throw new BusinessException("库存不足，下单失败");
        }
        product.setStock(remaining);
        productMapper.updateById(product);

        // 创建订单
        TradeOrder order = new TradeOrder();
        order.setOrderNo(generateOrderNo());
        order.setBuyerId(buyerId);
        order.setProductId(productId);
        order.setProductTitle(product.getTitle());
        order.setProductPrice(product.getPrice());
        order.setQuantity(quantity);
        order.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setStatus("PENDING");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);
        return order;
    }

    @Override
    public void cancelOrder(Long orderId, Long buyerId) {
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBuyerId().equals(buyerId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("只有待支付订单可以取消");
        }

        // 恢复库存
        Product product = productMapper.selectById(order.getProductId());
        if (product != null) {
            product.setStock(product.getStock() + order.getQuantity());
            productMapper.updateById(product);
        }

        order.setStatus("CANCELLED");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    public void payOrder(Long orderId, Long buyerId) {
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBuyerId().equals(buyerId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("订单状态不允许支付");
        }

        order.setStatus("PAID");
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    public List<TradeOrder> getOrdersByBuyer(Long buyerId) {
        return orderMapper.selectList(
                new LambdaQueryWrapper<TradeOrder>()
                        .eq(TradeOrder::getBuyerId, buyerId)
                        .orderByDesc(TradeOrder::getCreateTime)
        );
    }

    @Override
    public TradeOrder getOrderDetail(Long orderId) {
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "ORD" + timestamp + random;
    }
}
