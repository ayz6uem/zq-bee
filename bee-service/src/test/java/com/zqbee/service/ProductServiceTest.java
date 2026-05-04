package com.zqbee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.common.util.QRCodeUtil;
import com.zqbee.common.util.TraceCodeGenerator;
import com.zqbee.dao.mapper.HarvestRecordMapper;
import com.zqbee.dao.mapper.ProductMapper;
import com.zqbee.entity.HarvestRecord;
import com.zqbee.entity.Product;
import com.zqbee.entity.enums.ProductStatus;
import com.zqbee.service.dto.ProductDTO;
import com.zqbee.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("产品服务测试")
class ProductServiceTest {

    @Mock
    private ProductMapper productMapper;

    @Mock
    private HarvestRecordMapper harvestRecordMapper;

    @Mock
    private QualityTestService qualityTestService;

    @InjectMocks
    private ProductServiceImpl productService;

    private HarvestRecord testHarvest;
    private ProductDTO testDTO;

    @BeforeEach
    void setUp() {
        testHarvest = new HarvestRecord();
        testHarvest.setId(1L);
        testHarvest.setApiaryId(1L);
        testHarvest.setBatchNo("BATCH001");
        testHarvest.setMoistureContent(18.5);

        testDTO = new ProductDTO();
        testDTO.setHarvestBatchNo("BATCH001");
        testDTO.setName("野生蜂蜜");
        testDTO.setWeightGrams(500);
        testDTO.setPrice(98.00);
    }

    @Test
    @DisplayName("测试创建产品 - 正常")
    void testCreateProduct_Normal() {
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestService.canCreateProduct("BATCH001")).thenReturn(true);
        when(productMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(productMapper.insert(any(Product.class))).thenReturn(1);

        try (MockedStatic<TraceCodeGenerator> traceMock = mockStatic(TraceCodeGenerator.class);
             MockedStatic<QRCodeUtil> qrMock = mockStatic(QRCodeUtil.class)) {
            traceMock.when(() -> TraceCodeGenerator.generateTraceCode(anyLong())).thenReturn("TRACE2024001");
            qrMock.when(() -> QRCodeUtil.generateQRCodeBase64(anyString())).thenReturn("base64encoded");

            Product result = productService.createProduct(testDTO);

            assertNotNull(result);
            assertEquals(ProductStatus.IN_STOCK, result.getStatus());
            assertNotNull(result.getTraceCode());
            assertNotNull(result.getQrCodeUrl());
        }
    }

    @Test
    @DisplayName("测试创建产品 - 采蜜批次不存在")
    void testCreateProduct_HarvestNotExists() {
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BusinessException.class, () -> productService.createProduct(testDTO));
    }

    @Test
    @DisplayName("测试创建产品 - 质检不合格")
    void testCreateProduct_QualityTestFailed() {
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestService.canCreateProduct("BATCH001")).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class, () -> productService.createProduct(testDTO));
        assertEquals("质检不合格，无法创建产品", exception.getMessage());
    }

    @Test
    @DisplayName("测试创建产品 - 含水量超过20%")
    void testCreateProduct_HighMoisture() {
        testHarvest.setMoistureContent(21.5);
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestService.canCreateProduct("BATCH001")).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> productService.createProduct(testDTO));
        assertEquals("含水量超过20%，不可装瓶销售", exception.getMessage());
    }

    @Test
    @DisplayName("测试获取产品详情")
    void testGetProductById() {
        Product product = new Product();
        product.setId(1L);
        product.setTraceCode("TRACE001");
        product.setName("野生蜂蜜");

        when(productMapper.selectById(1L)).thenReturn(product);

        Product result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals("TRACE001", result.getTraceCode());
    }

    @Test
    @DisplayName("测试获取产品详情 - 不存在")
    void testGetProductById_NotExists() {
        when(productMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> productService.getProductById(999L));
    }

    @Test
    @DisplayName("测试通过溯源码获取产品")
    void testGetProductByTraceCode() {
        Product product = new Product();
        product.setId(1L);
        product.setTraceCode("TRACE001");

        when(productMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(product);

        Product result = productService.getProductByTraceCode("TRACE001");

        assertNotNull(result);
        assertEquals("TRACE001", result.getTraceCode());
    }

    @Test
    @DisplayName("测试通过溯源码获取产品 - 不存在")
    void testGetProductByTraceCode_NotExists() {
        when(productMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BusinessException.class, () -> productService.getProductByTraceCode("NONEXISTENT"));
    }

    @Test
    @DisplayName("测试生成溯源码")
    void testGenerateTraceCode() {
        try (MockedStatic<TraceCodeGenerator> mocked = mockStatic(TraceCodeGenerator.class)) {
            mocked.when(() -> TraceCodeGenerator.generateTraceCode(anyLong())).thenReturn("TRACE2024001");
            when(productMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

            String traceCode = productService.generateTraceCode(1L);

            assertNotNull(traceCode);
            assertTrue(traceCode.startsWith("TRACE"));
        }
    }

    @Test
    @DisplayName("测试生成二维码")
    void testGenerateQRCode() {
        try (MockedStatic<QRCodeUtil> mocked = mockStatic(QRCodeUtil.class)) {
            mocked.when(() -> QRCodeUtil.generateQRCodeBase64(anyString())).thenReturn("base64encoded");

            String qrCode = productService.generateQRCode("TRACE001");

            assertNotNull(qrCode);
            assertEquals("base64encoded", qrCode);
        }
    }
}
