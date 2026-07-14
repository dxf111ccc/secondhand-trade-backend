package com.example.trade.service;

import com.example.trade.entity.TradeOrder;

import java.util.List;

public interface OrderService {

    TradeOrder createOrder(Long buyerId, Long productId, Integer quantity);

    void cancelOrder(Long orderId, Long buyerId);

    void payOrder(Long orderId, Long buyerId);

    List<TradeOrder> getOrdersByBuyer(Long buyerId);

    TradeOrder getOrderDetail(Long orderId);
}
