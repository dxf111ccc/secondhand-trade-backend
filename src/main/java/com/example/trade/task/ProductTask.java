package com.example.trade.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.trade.entity.Product;
import com.example.trade.mapper.ProductMapper;
import com.example.trade.service.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductTask {

    private final ProductMapper productMapper;

    private final StatsService statsService;

    /**
     * 每天凌晨1点自动下架过期抢购商品
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void expireFlashSaleProducts() {
        log.info("开始检查过期抢购商品...");
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getFlashSale, 1)
                        .eq(Product::getStatus, "ON_SALE")
                        .lt(Product::getFlashEndTime, LocalDateTime.now())
        );

        for (Product product : products) {
            product.setStatus("OFF_SALE");
            productMapper.updateById(product);
            log.info("抢购商品已过期下架: {}", product.getTitle());
        }

        if (products.isEmpty()) {
            log.info("没有需要下架的过期抢购商品");
        } else {
            log.info("共下架 {} 个过期抢购商品", products.size());
        }
    }

    /**
     * 每天凌晨2点统计热销商品
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyHotProductStats() {
        log.info("开始统计热销商品...");
        statsService.recordDailyHotProducts();
    }
}
