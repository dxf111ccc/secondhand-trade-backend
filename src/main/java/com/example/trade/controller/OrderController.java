package com.example.trade.controller;

import com.example.trade.common.Result;
import com.example.trade.entity.TradeOrder;
import com.example.trade.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Result<TradeOrder> createOrder(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer quantity = params.get("quantity") != null ? Integer.valueOf(params.get("quantity").toString()) : 1;
        TradeOrder order = orderService.createOrder(userId, productId, quantity);
        return Result.success("下单成功", order);
    }

    @PostMapping("/cancel/{id}")
    public Result<Void> cancelOrder(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.cancelOrder(id, userId);
        return Result.success("订单取消成功", null);
    }

    @PostMapping("/pay/{id}")
    public Result<Void> payOrder(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.payOrder(id, userId);
        return Result.success("支付成功", null);
    }

    @GetMapping("/list")
    public Result<List<TradeOrder>> getOrders(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<TradeOrder> orders = orderService.getOrdersByBuyer(userId);
        return Result.success(orders);
    }

    @GetMapping("/{id}")
    public Result<TradeOrder> getOrderDetail(@PathVariable Long id) {
        TradeOrder order = orderService.getOrderDetail(id);
        return Result.success(order);
    }
}
