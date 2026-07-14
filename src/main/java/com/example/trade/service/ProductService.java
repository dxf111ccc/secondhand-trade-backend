package com.example.trade.service;

import com.example.trade.common.PageResult;
import com.example.trade.entity.Product;

import java.util.List;

public interface ProductService {

    PageResult<Product> listProducts(String category, String keyword, String status, Integer flashSale, int page, int size);

    Product getProductById(Long id);

    List<Product> listFlashSaleProducts();

    void addProduct(Product product);

    void updateProduct(Product product);

    void deleteProduct(Long id);

    void onShelf(Long id);

    void offShelf(Long id);

    void incrementViewCount(Long id);
}
