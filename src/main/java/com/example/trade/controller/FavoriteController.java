package com.example.trade.controller;

import com.example.trade.common.Result;
import com.example.trade.entity.Product;
import com.example.trade.service.FavoriteService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/add")
    public Result<Void> addFavorite(@RequestBody Map<String, Long> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = params.get("productId");
        favoriteService.addFavorite(userId, productId);
        return Result.success("收藏成功", null);
    }

    @DeleteMapping("/remove")
    public Result<Void> removeFavorite(@RequestBody Map<String, Long> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = params.get("productId");
        favoriteService.removeFavorite(userId, productId);
        return Result.success("取消收藏成功", null);
    }

    @GetMapping("/list")
    public Result<List<Product>> getFavorites(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Product> list = favoriteService.getFavorites(userId);
        return Result.success(list);
    }
}
