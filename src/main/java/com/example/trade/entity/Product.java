package com.example.trade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("products")
public class Product {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sellerId;

    private String title;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private String category;

    private String coverImage;

    private String status;

    private Integer stock;

    private Integer flashSale;

    private LocalDateTime flashStartTime;

    private LocalDateTime flashEndTime;

    private Integer viewCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
