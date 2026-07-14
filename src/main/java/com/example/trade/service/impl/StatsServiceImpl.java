package com.example.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.trade.entity.HotProduct;
import com.example.trade.entity.TradeOrder;
import com.example.trade.mapper.HotProductMapper;
import com.example.trade.mapper.OrderMapper;
import com.example.trade.service.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final OrderMapper orderMapper;

    private final HotProductMapper hotProductMapper;

    @Override
    public void recordDailyHotProducts() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("开始统计 {} 的热销商品", yesterday);

        // 统计前一天已支付/已完成的订单
        List<TradeOrder> orders = orderMapper.selectList(
                new LambdaQueryWrapper<TradeOrder>()
                        .in(TradeOrder::getStatus, "PAID", "COMPLETED")
                        .ge(TradeOrder::getPayTime, yesterday.atStartOfDay())
                        .lt(TradeOrder::getPayTime, yesterday.plusDays(1).atStartOfDay())
        );

        // 按商品ID分组统计销量
        Map<Long, Integer> salesMap = orders.stream()
                .collect(Collectors.groupingBy(
                        TradeOrder::getProductId,
                        Collectors.summingInt(TradeOrder::getQuantity)
                ));

        // 写入 hot_products 表
        for (Map.Entry<Long, Integer> entry : salesMap.entrySet()) {
            HotProduct hotProduct = new HotProduct();
            hotProduct.setProductId(entry.getKey());
            hotProduct.setDailySales(entry.getValue());
            hotProduct.setStatDate(yesterday);
            hotProductMapper.insert(hotProduct);
        }

        log.info("热销商品统计完成, 共 {} 条记录", salesMap.size());
    }
}
