package com.example.trade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("hot_products")
public class HotProduct {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;

    private Integer dailySales;

    private LocalDate statDate;
}
