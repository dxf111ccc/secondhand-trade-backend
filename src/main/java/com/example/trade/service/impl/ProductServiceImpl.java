package com.example.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.trade.common.BusinessException;
import com.example.trade.common.PageResult;
import com.example.trade.entity.Product;
import com.example.trade.mapper.ProductMapper;
import com.example.trade.service.ProductService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    private final Cache<String, List<Product>> productCache = Caffeine.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .maximumSize(100)
            .build();

    @Override
    public PageResult<Product> listProducts(String category, String keyword, String status, Integer flashSale, int page, int size) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Product::getCategory, category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getTitle, keyword);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Product::getStatus, status);
        }
        if (flashSale != null && flashSale == 1) {
            wrapper.eq(Product::getFlashSale, 1);
        }
        wrapper.ne(Product::getStatus, "DELETED");
        wrapper.orderByDesc(Product::getCreateTime);

        Page<Product> pageParam = new Page<>(page, size);
        Page<Product> result = productMapper.selectPage(pageParam, wrapper);
        List<Product> list = result.getRecords().stream().peek(p -> p.setViewCount(p.getViewCount() + 0)).collect(Collectors.toList());
        return new PageResult<>(list, result.getTotal(), page, size);
    }

    @Override
    public Product getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || "DELETED".equals(product.getStatus())) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    @Override
    public List<Product> listFlashSaleProducts() {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getFlashSale, 1);
        wrapper.eq(Product::getStatus, "ON_SALE");
        wrapper.gt(Product::getStock, 0);
        wrapper.orderByDesc(Product::getCreateTime);
        return productMapper.selectList(wrapper);
    }

    @Override
    public void addProduct(Product product) {
        product.setStatus("ON_SALE");
        product.setViewCount(0);
        productMapper.insert(product);
    }

    @Override
    public void updateProduct(Product product) {
        Product existing = productMapper.selectById(product.getId());
        if (existing == null) {
            throw new BusinessException("商品不存在");
        }
        productMapper.updateById(product);
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        product.setStatus("DELETED");
        productMapper.updateById(product);
    }

    @Override
    public void onShelf(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        product.setStatus("ON_SALE");
        productMapper.updateById(product);
    }

    @Override
    public void offShelf(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        product.setStatus("OFF_SALE");
        productMapper.updateById(product);
    }

    @Override
    public void incrementViewCount(Long id) {
        Product product = productMapper.selectById(id);
        if (product != null) {
            product.setViewCount(product.getViewCount() + 1);
            productMapper.updateById(product);
        }
    }
}
