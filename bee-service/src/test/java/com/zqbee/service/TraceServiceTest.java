package com.zqbee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.dao.mapper.*;
import com.zqbee.entity.*;
import com.zqbee.entity.enums.*;
import com.zqbee.service.dto.TraceInfoDTO;
import com.zqbee.service.impl.TraceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("溯源服务测试")
class TraceServiceTest {

    @Mock
    private ProductMapper productMapper;

    @Mock
    private HarvestRecordMapper harvestRecordMapper;

    @Mock
    private HiveMapper hiveMapper;

    @Mock
    private ApiaryMapper apiaryMapper;

    @Mock
    private QualityTestMapper qualityTestMapper;

    @InjectMocks
    private TraceServiceImpl traceService;

    private Product testProduct;
    private HarvestRecord testHarvest;
    private Hive testHive;
    private Apiary testApiary;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setTraceCode("TRACE2024001");
        testProduct.setHarvestBatchNo("BATCH001");
        testProduct.setName("野生蜂蜜");
        testProduct.setHoneyType(HoneyType.WILDFLOWER);
        testProduct.setWeightGrams(500);
        testProduct.setFloraSource("野生花卉");
        testProduct.setHarvestSeason("2024年夏季");
        testProduct.setShelfLife("24个月");
        testProduct.setStorageAdvice("阴凉干燥处保存");

        testHarvest = new HarvestRecord();
        testHarvest.setId(1L);
        testHarvest.setHiveId(1L);
        testHarvest.setBatchNo("BATCH001");
        testHarvest.setHoneyType(HoneyType.WILDFLOWER);
        testHarvest.setWeightKg(25.5);
        testHarvest.setMoistureContent(18.5);
        testHarvest.setColor(HoneyColor.AMBER);
        testHarvest.setFlavor("花香浓郁，口感醇厚");
        testHarvest.setExtractionMethod(ExtractionMethod.COLD_PRESSED);
        testHarvest.setHarvestDate(LocalDate.of(2024, 6, 15));

        testHive = new Hive();
        testHive.setId(1L);
        testHive.setApiaryId(1L);
        testHive.setHiveNo("H001");

        testApiary = new Apiary();
        testApiary.setId(1L);
        testApiary.setName("青山养蜂场");
        testApiary.setAltitude(500);
        testApiary.setEnvironmentType(EnvironmentType.MOUNTAIN);
    }

    @Test
    @DisplayName("测试溯源查询 - 完整链路")
    void testGetTraceInfo_Complete() {
        QualityTest test1 = new QualityTest();
        test1.setTestType(TestType.MOISTURE);
        test1.setResult("18.5%");
        test1.setStandard("≤20%");
        test1.setPassed(YesNo.YES);

        QualityTest test2 = new QualityTest();
        test2.setTestType(TestType.HMF);
        test2.setResult("25mg/kg");
        test2.setStandard("≤40mg/kg");
        test2.setPassed(YesNo.YES);

        when(productMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testProduct);
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        when(apiaryMapper.selectById(1L)).thenReturn(testApiary);
        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(test1, test2));

        TraceInfoDTO result = traceService.getTraceInfo("TRACE2024001");

        assertNotNull(result);
        assertEquals("TRACE2024001", result.getTraceCode());
        assertEquals("野生蜂蜜", result.getProductName());
        assertTrue(result.getAllQualityPassed());

        assertNotNull(result.getApiary());
        assertEquals("青山养蜂场", result.getApiary().getName());

        assertNotNull(result.getHarvest());
        assertEquals(25.5, result.getHarvest().getWeightKg());

        assertNotNull(result.getQualityTests());
        assertEquals(2, result.getQualityTests().size());

        assertNotNull(result.getBeekeeper());
    }

    @Test
    @DisplayName("测试溯源查询 - 产品不存在")
    void testGetTraceInfo_ProductNotExists() {
        when(productMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BusinessException.class, () -> traceService.getTraceInfo("INVALID_CODE"));
    }

    @Test
    @DisplayName("测试溯源查询 - 采蜜记录不存在")
    void testGetTraceInfo_HarvestNotExists() {
        when(productMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testProduct);
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BusinessException.class, () -> traceService.getTraceInfo("TRACE2024001"));
    }

    @Test
    @DisplayName("测试溯源查询 - 蜂箱不存在但仍可查询")
    void testGetTraceInfo_HiveNotExists() {
        when(productMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testProduct);
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(hiveMapper.selectById(1L)).thenReturn(null);
        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        TraceInfoDTO result = traceService.getTraceInfo("TRACE2024001");

        assertNotNull(result);
        assertEquals("TRACE2024001", result.getTraceCode());
    }

    @Test
    @DisplayName("测试溯源查询 - 有未通过的质检")
    void testGetTraceInfo_WithFailedQualityTest() {
        QualityTest test1 = new QualityTest();
        test1.setTestType(TestType.MOISTURE);
        test1.setResult("18.5%");
        test1.setPassed(YesNo.YES);

        QualityTest test2 = new QualityTest();
        test2.setTestType(TestType.HMF);
        test2.setResult("50mg/kg");
        test2.setPassed(YesNo.NO);

        when(productMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testProduct);
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        when(apiaryMapper.selectById(1L)).thenReturn(testApiary);
        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(test1, test2));

        TraceInfoDTO result = traceService.getTraceInfo("TRACE2024001");

        assertNotNull(result);
        assertFalse(result.getAllQualityPassed());
    }

    @Test
    @DisplayName("测试溯源查询 - 没有质检记录")
    void testGetTraceInfo_NoQualityTests() {
        when(productMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testProduct);
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        when(apiaryMapper.selectById(1L)).thenReturn(testApiary);
        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        TraceInfoDTO result = traceService.getTraceInfo("TRACE2024001");

        assertNotNull(result);
        assertTrue(result.getAllQualityPassed());
        assertNotNull(result.getQualityTests());
        assertEquals(0, result.getQualityTests().size());
    }
}
