package com.zqbee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.common.util.JsonUtil;
import com.zqbee.common.util.QRCodeUtil;
import com.zqbee.common.util.TraceCodeGenerator;
import com.zqbee.dao.mapper.HarvestRecordMapper;
import com.zqbee.dao.mapper.ProductMapper;
import com.zqbee.entity.HarvestRecord;
import com.zqbee.entity.Product;
import com.zqbee.entity.enums.ProductStatus;
import com.zqbee.service.ProductService;
import com.zqbee.service.QualityTestService;
import com.zqbee.service.dto.ProductDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final HarvestRecordMapper harvestRecordMapper;
    private final QualityTestService qualityTestService;

    @Override
    @Transactional
    public Product createProduct(ProductDTO dto) {
        HarvestRecord harvest = harvestRecordMapper.selectOne(
                new LambdaQueryWrapper<HarvestRecord>()
                        .eq(HarvestRecord::getBatchNo, dto.getHarvestBatchNo())
        );
        if (harvest == null) {
            throw new BusinessException("采蜜批次不存在");
        }

        if (!qualityTestService.canCreateProduct(dto.getHarvestBatchNo())) {
            throw new BusinessException("质检不合格，无法创建产品");
        }

        if (harvest.getMoistureContent() != null && harvest.getMoistureContent() > 20.0) {
            throw new BusinessException("含水量超过20%，不可装瓶销售");
        }

        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        
        if (product.getTraceCode() == null || product.getTraceCode().isEmpty()) {
            product.setTraceCode(generateTraceCode(harvest.getApiaryId()));
        }
        
        if (product.getQrCodeUrl() == null || product.getQrCodeUrl().isEmpty()) {
            product.setQrCodeUrl(generateQRCode(product.getTraceCode()));
        }
        
        if (dto.getImages() != null) {
            product.setImages(JsonUtil.toJsonString(dto.getImages()));
        }
        
        product.setStatus(ProductStatus.IN_STOCK);

        productMapper.insert(product);
        return product;
    }

    @Override
    public Product getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("产品不存在");
        }
        return product;
    }

    @Override
    public Product getProductByTraceCode(String traceCode) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getTraceCode, traceCode);
        Product product = productMapper.selectOne(wrapper);
        if (product == null) {
            throw new BusinessException("溯源码不存在");
        }
        return product;
    }

    @Override
    public Page<Product> listProducts(int page, int size) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Product::getCreatedAt);
        return productMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<Product> getProductsByBatchNo(String batchNo) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getHarvestBatchNo, batchNo)
               .orderByDesc(Product::getCreatedAt);
        return productMapper.selectList(wrapper);
    }

    @Override
    public String generateTraceCode(Long apiaryId) {
        String traceCode;
        int attempts = 0;
        do {
            traceCode = TraceCodeGenerator.generateTraceCode(apiaryId);
            attempts++;
        } while (isTraceCodeExists(traceCode) && attempts < 10);
        
        if (attempts >= 10) {
            throw new BusinessException("生成溯源码失败，请重试");
        }
        return traceCode;
    }

    @Override
    public String generateQRCode(String traceCode) {
        return QRCodeUtil.generateQRCodeBase64(traceCode);
    }

    private boolean isTraceCodeExists(String traceCode) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getTraceCode, traceCode);
        return productMapper.selectCount(wrapper) > 0;
    }
}
