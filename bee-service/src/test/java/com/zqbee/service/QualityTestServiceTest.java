package com.zqbee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.dao.mapper.HarvestRecordMapper;
import com.zqbee.dao.mapper.QualityTestMapper;
import com.zqbee.entity.HarvestRecord;
import com.zqbee.entity.QualityTest;
import com.zqbee.entity.enums.HarvestStatus;
import com.zqbee.entity.enums.TestType;
import com.zqbee.entity.enums.YesNo;
import com.zqbee.service.dto.QualityTestDTO;
import com.zqbee.service.impl.QualityTestServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("质检服务测试")
class QualityTestServiceTest {

    @Mock
    private QualityTestMapper qualityTestMapper;

    @Mock
    private HarvestRecordMapper harvestRecordMapper;

    @InjectMocks
    private QualityTestServiceImpl qualityTestService;

    private HarvestRecord testHarvest;
    private QualityTestDTO testDTO;

    @BeforeEach
    void setUp() {
        testHarvest = new HarvestRecord();
        testHarvest.setId(1L);
        testHarvest.setBatchNo("BATCH001");
        testHarvest.setStatus(HarvestStatus.EXTRACTED);

        testDTO = new QualityTestDTO();
        testDTO.setHarvestBatchNo("BATCH001");
        testDTO.setTestType(TestType.MOISTURE);
        testDTO.setResult("18.5%");
        testDTO.setTestedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("测试创建质检记录 - 正常")
    void testCreateQualityTest_Normal() {
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestMapper.insert(any(QualityTest.class))).thenReturn(1);

        QualityTest result = qualityTestService.createQualityTest(testDTO);

        assertNotNull(result);
        assertNotNull(result.getPassed());
        verify(harvestRecordMapper).updateById(any(HarvestRecord.class));
    }

    @Test
    @DisplayName("测试创建质检记录 - 采蜜批次不存在")
    void testCreateQualityTest_HarvestNotExists() {
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BusinessException.class, () -> qualityTestService.createQualityTest(testDTO));
    }

    @Test
    @DisplayName("测试判断所有质检是否通过 - 全部通过")
    void testIsAllTestsPassed_AllPassed() {
        QualityTest test1 = new QualityTest();
        test1.setPassed(YesNo.YES);

        QualityTest test2 = new QualityTest();
        test2.setPassed(YesNo.YES);

        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(test1, test2));

        assertTrue(qualityTestService.isAllTestsPassed("BATCH001"));
    }

    @Test
    @DisplayName("测试判断所有质检是否通过 - 有未通过")
    void testIsAllTestsPassed_SomeFailed() {
        QualityTest test1 = new QualityTest();
        test1.setPassed(YesNo.YES);

        QualityTest test2 = new QualityTest();
        test2.setPassed(YesNo.NO);

        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(test1, test2));

        assertFalse(qualityTestService.isAllTestsPassed("BATCH001"));
    }

    @Test
    @DisplayName("测试判断所有质检是否通过 - 没有质检记录")
    void testIsAllTestsPassed_NoTests() {
        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        assertFalse(qualityTestService.isAllTestsPassed("BATCH001"));
    }

    @Test
    @DisplayName("测试判断是否可以创建产品 - 全部通过")
    void testCanCreateProduct_AllPassed() {
        QualityTest test1 = new QualityTest();
        test1.setPassed(YesNo.YES);

        QualityTest test2 = new QualityTest();
        test2.setPassed(YesNo.YES);

        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(test1, test2));

        assertTrue(qualityTestService.canCreateProduct("BATCH001"));
    }

    @Test
    @DisplayName("测试判断是否可以创建产品 - 有未通过")
    void testCanCreateProduct_SomeFailed() {
        QualityTest test1 = new QualityTest();
        test1.setPassed(YesNo.YES);

        QualityTest test2 = new QualityTest();
        test2.setPassed(YesNo.NO);

        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(test1, test2));

        assertFalse(qualityTestService.canCreateProduct("BATCH001"));
    }

    @Test
    @DisplayName("测试判断是否可以创建产品 - 没有质检记录")
    void testCanCreateProduct_NoTests() {
        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        assertFalse(qualityTestService.canCreateProduct("BATCH001"));
    }

    @Test
    @DisplayName("测试获取质检记录详情")
    void testGetTestById() {
        QualityTest test = new QualityTest();
        test.setId(1L);
        test.setTestType(TestType.MOISTURE);
        test.setResult("18.5%");

        when(qualityTestMapper.selectById(1L)).thenReturn(test);

        QualityTest result = qualityTestService.getTestById(1L);

        assertNotNull(result);
        assertEquals(TestType.MOISTURE, result.getTestType());
    }

    @Test
    @DisplayName("测试获取质检记录详情 - 不存在")
    void testGetTestById_NotExists() {
        when(qualityTestMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> qualityTestService.getTestById(999L));
    }

    @Test
    @DisplayName("测试通过批次号获取质检记录")
    void testGetTestsByBatchNo() {
        QualityTest test1 = new QualityTest();
        test1.setTestType(TestType.MOISTURE);

        QualityTest test2 = new QualityTest();
        test2.setTestType(TestType.HMF);

        when(qualityTestMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(test1, test2));

        List<QualityTest> results = qualityTestService.getTestsByBatchNo("BATCH001");

        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("测试创建质检记录 - 自动判定结果（含水量合格）")
    void testCreateQualityTest_AutoEvaluateMoisturePass() {
        testDTO.setTestType(TestType.MOISTURE);
        testDTO.setResult("18.5%");

        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestMapper.insert(any(QualityTest.class))).thenReturn(1);

        QualityTest result = qualityTestService.createQualityTest(testDTO);

        assertNotNull(result);
        assertEquals(YesNo.YES, result.getPassed());
    }

    @Test
    @DisplayName("测试创建质检记录 - 自动判定结果（含水量不合格）")
    void testCreateQualityTest_AutoEvaluateMoistureFail() {
        testDTO.setTestType(TestType.MOISTURE);
        testDTO.setResult("21.0%");

        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestMapper.insert(any(QualityTest.class))).thenReturn(1);

        QualityTest result = qualityTestService.createQualityTest(testDTO);

        assertNotNull(result);
        assertEquals(YesNo.NO, result.getPassed());
    }

    @Test
    @DisplayName("测试创建质检记录 - 自动判定结果（HMF合格）")
    void testCreateQualityTest_AutoEvaluateHMFPass() {
        testDTO.setTestType(TestType.HMF);
        testDTO.setResult("25.0 mg/kg");

        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestMapper.insert(any(QualityTest.class))).thenReturn(1);

        QualityTest result = qualityTestService.createQualityTest(testDTO);

        assertNotNull(result);
        assertEquals(YesNo.YES, result.getPassed());
    }

    @Test
    @DisplayName("测试创建质检记录 - 自动判定结果（HMF不合格）")
    void testCreateQualityTest_AutoEvaluateHMFFail() {
        testDTO.setTestType(TestType.HMF);
        testDTO.setResult("50.0 mg/kg");

        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestMapper.insert(any(QualityTest.class))).thenReturn(1);

        QualityTest result = qualityTestService.createQualityTest(testDTO);

        assertNotNull(result);
        assertEquals(YesNo.NO, result.getPassed());
    }

    @Test
    @DisplayName("测试创建质检记录 - 自动判定结果（淀粉酶值合格）")
    void testCreateQualityTest_AutoEvaluateDiastasePass() {
        testDTO.setTestType(TestType.DIASTASE_NUMBER);
        testDTO.setResult("10.0");

        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestMapper.insert(any(QualityTest.class))).thenReturn(1);

        QualityTest result = qualityTestService.createQualityTest(testDTO);

        assertNotNull(result);
        assertEquals(YesNo.YES, result.getPassed());
    }

    @Test
    @DisplayName("测试创建质检记录 - 自动判定结果（淀粉酶值不合格）")
    void testCreateQualityTest_AutoEvaluateDiastaseFail() {
        testDTO.setTestType(TestType.DIASTASE_NUMBER);
        testDTO.setResult("5.0");

        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestMapper.insert(any(QualityTest.class))).thenReturn(1);

        QualityTest result = qualityTestService.createQualityTest(testDTO);

        assertNotNull(result);
        assertEquals(YesNo.NO, result.getPassed());
    }

    @Test
    @DisplayName("测试创建质检记录 - 抗生素残留合格")
    void testCreateQualityTest_AntibioticPass() {
        testDTO.setTestType(TestType.ANTIBIOTIC_RESIDUE);
        testDTO.setResult("未检出");

        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testHarvest);
        when(qualityTestMapper.insert(any(QualityTest.class))).thenReturn(1);

        QualityTest result = qualityTestService.createQualityTest(testDTO);

        assertNotNull(result);
        assertEquals(YesNo.YES, result.getPassed());
    }
}
