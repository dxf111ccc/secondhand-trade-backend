package com.example.trade.service;

import com.example.trade.entity.Favorite;
import com.example.trade.entity.Product;

import java.util.List;

public interface FavoriteService {

    void addFavorite(Long userId, Long productId);

    void removeFavorite(Long userId, Long productId);

    List<Product> getFavorites(Long userId);
}
