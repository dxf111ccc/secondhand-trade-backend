package com.example.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.trade.common.BusinessException;
import com.example.trade.entity.Favorite;
import com.example.trade.entity.Product;
import com.example.trade.mapper.FavoriteMapper;
import com.example.trade.mapper.ProductMapper;
import com.example.trade.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;

    private final ProductMapper productMapper;

    @Override
    public void addFavorite(Long userId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || "DELETED".equals(product.getStatus())) {
            throw new BusinessException("商品不存在");
        }

        Favorite existing = favoriteMapper.selectOne(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getProductId, productId)
        );
        if (existing != null) {
            throw new BusinessException("已收藏该商品");
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favoriteMapper.insert(favorite);
    }

    @Override
    public void removeFavorite(Long userId, Long productId) {
        favoriteMapper.delete(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getProductId, productId)
        );
    }

    @Override
    public List<Product> getFavorites(Long userId) {
        List<Favorite> favorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreateTime)
        );
        if (favorites.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> productIds = favorites.stream().map(Favorite::getProductId).collect(Collectors.toList());
        return productMapper.selectBatchIds(productIds).stream()
                .filter(p -> !"DELETED".equals(p.getStatus()))
                .collect(Collectors.toList());
    }
}
