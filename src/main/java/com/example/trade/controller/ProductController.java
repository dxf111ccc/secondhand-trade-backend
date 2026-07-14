package com.example.trade.controller;

import com.example.trade.common.PageResult;
import com.example.trade.common.Result;
import com.example.trade.entity.Product;
import com.example.trade.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/list")
    public Result<PageResult<Product>> listProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer flashSale,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Product> result = productService.listProducts(category, keyword, status, flashSale, page, size);
        return Result.success(result);
    }

    @GetMapping("/flash")
    public Result<List<Product>> listFlashSaleProducts() {
        List<Product> list = productService.listFlashSaleProducts();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable Long id, HttpServletRequest request) {
        Product product = productService.getProductById(id);
        productService.incrementViewCount(id);
        return Result.success(product);
    }

    @PostMapping("/add")
    public Result<Void> addProduct(@RequestBody Product product, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        product.setSellerId(userId);
        productService.addProduct(product);
        return Result.success("商品发布成功", null);
    }

    @PutMapping("/update")
    public Result<Void> updateProduct(@RequestBody Product product) {
        productService.updateProduct(product);
        return Result.success("商品更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success("商品删除成功", null);
    }

    @PutMapping("/{id}/on-shelf")
    public Result<Void> onShelf(@PathVariable Long id) {
        productService.onShelf(id);
        return Result.success("上架成功", null);
    }

    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelf(@PathVariable Long id) {
        productService.offShelf(id);
        return Result.success("下架成功", null);
    }
}
