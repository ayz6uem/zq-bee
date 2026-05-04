package com.zqbee.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.result.Result;
import com.zqbee.entity.Product;
import com.zqbee.service.ProductService;
import com.zqbee.service.dto.ProductDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "产品管理", description = "产品相关接口")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "创建蜂蜜产品（生成溯源码）")
    @PostMapping
    public Result<Product> createProduct(@Valid @RequestBody ProductDTO dto) {
        return Result.success(productService.createProduct(dto));
    }

    @Operation(summary = "获取产品列表")
    @GetMapping
    public Result<Page<Product>> listProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(productService.listProducts(page, size));
    }

    @Operation(summary = "获取产品详情")
    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable Long id) {
        return Result.success(productService.getProductById(id));
    }

    @Operation(summary = "获取采蜜批次的产品列表")
    @GetMapping("/batch/{batchNo}")
    public Result<List<Product>> getProductsByBatchNo(@PathVariable String batchNo) {
        return Result.success(productService.getProductsByBatchNo(batchNo));
    }
}
