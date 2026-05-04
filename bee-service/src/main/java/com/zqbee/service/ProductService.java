package com.zqbee.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.entity.Product;
import com.zqbee.service.dto.ProductDTO;

import java.util.List;

public interface ProductService {

    Product createProduct(ProductDTO dto);

    Product getProductById(Long id);

    Product getProductByTraceCode(String traceCode);

    Page<Product> listProducts(int page, int size);

    List<Product> getProductsByBatchNo(String batchNo);

    String generateTraceCode(Long apiaryId);

    String generateQRCode(String traceCode);
}
