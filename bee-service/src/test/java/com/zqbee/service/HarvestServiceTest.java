package com.zqbee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.common.util.TraceCodeGenerator;
import com.zqbee.dao.mapper.HarvestRecordMapper;
import com.zqbee.dao.mapper.HiveMapper;
import com.zqbee.entity.HarvestRecord;
import com.zqbee.entity.Hive;
import com.zqbee.entity.enums.HarvestStatus;
import com.zqbee.entity.enums.HoneyType;
import com.zqbee.service.dto.HarvestRecordDTO;
import com.zqbee.service.impl.HarvestServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("采蜜服务测试")
class HarvestServiceTest {

    @Mock
    private HarvestRecordMapper harvestRecordMapper;

    @Mock
    private HiveMapper hiveMapper;

    @InjectMocks
    private HarvestServiceImpl harvestService;

    private Hive testHive;
    private HarvestRecordDTO testDTO;

    @BeforeEach
    void setUp() {
        testHive = new Hive();
        testHive.setId(1L);
        testHive.setApiaryId(1L);

        testDTO = new HarvestRecordDTO();
        testDTO.setHiveId(1L);
        testDTO.setHoneyType(HoneyType.WILDFLOWER);
        testDTO.setWeightKg(25.5);
        testDTO.setMoistureContent(18.5);
        testDTO.setHarvestDate(LocalDate.now());
    }

    @Test
    @DisplayName("测试含水量检查 - 超过20%")
    void testIsMoistureTooHigh_True() {
        assertTrue(harvestService.isMoistureTooHigh(21.0));
    }

    @Test
    @DisplayName("测试含水量检查 - 未超过20%")
    void testIsMoistureTooHigh_False() {
        assertFalse(harvestService.isMoistureTooHigh(19.0));
    }

    @Test
    @DisplayName("测试含水量检查 - 刚好20%")
    void testIsMoistureTooHigh_Exactly20() {
        assertFalse(harvestService.isMoistureTooHigh(20.0));
    }

    @Test
    @DisplayName("测试含水量检查 - null值")
    void testIsMoistureTooHigh_Null() {
        assertFalse(harvestService.isMoistureTooHigh(null));
    }

    @Test
    @DisplayName("测试批次号存在检查")
    void testIsBatchNoExists() {
        when(harvestRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        assertTrue(harvestService.isBatchNoExists("TEST2024001"));
    }

    @Test
    @DisplayName("测试批次号不存在")
    void testIsBatchNoNotExists() {
        when(harvestRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        assertFalse(harvestService.isBatchNoExists("TEST2024001"));
    }

    @Test
    @DisplayName("测试创建采蜜记录 - 正常")
    void testCreateHarvest_Normal() {
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        when(harvestRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(harvestRecordMapper.insert(any(HarvestRecord.class))).thenReturn(1);

        HarvestRecord result = harvestService.createHarvest(testDTO);

        assertNotNull(result);
        assertEquals(HarvestStatus.EXTRACTED, result.getStatus());
        assertFalse(result.getMoistureTooHigh());
    }

    @Test
    @DisplayName("测试创建采蜜记录 - 含水量超过20%")
    void testCreateHarvest_HighMoisture() {
        testDTO.setMoistureContent(21.5);
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        when(harvestRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(harvestRecordMapper.insert(any(HarvestRecord.class))).thenReturn(1);

        HarvestRecord result = harvestService.createHarvest(testDTO);

        assertNotNull(result);
        assertTrue(result.getMoistureTooHigh());
    }

    @Test
    @DisplayName("测试创建采蜜记录 - 蜂箱不存在")
    void testCreateHarvest_HiveNotExists() {
        when(hiveMapper.selectById(999L)).thenReturn(null);
        testDTO.setHiveId(999L);

        assertThrows(BusinessException.class, () -> harvestService.createHarvest(testDTO));
    }

    @Test
    @DisplayName("测试创建采蜜记录 - 批次号已存在")
    void testCreateHarvest_BatchNoExists() {
        testDTO.setBatchNo("EXISTING001");
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        when(harvestRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        assertThrows(BusinessException.class, () -> harvestService.createHarvest(testDTO));
    }

    @Test
    @DisplayName("测试生成唯一批次号")
    void testGenerateUniqueBatchNo() {
        try (MockedStatic<TraceCodeGenerator> mocked = mockStatic(TraceCodeGenerator.class)) {
            mocked.when(() -> TraceCodeGenerator.generateBatchNo(anyLong())).thenReturn("BATCH2024001");
            when(harvestRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

            String batchNo = harvestService.generateUniqueBatchNo(1L);

            assertNotNull(batchNo);
            assertTrue(batchNo.startsWith("BATCH"));
        }
    }

    @Test
    @DisplayName("测试获取采蜜记录详情")
    void testGetHarvestById() {
        HarvestRecord record = new HarvestRecord();
        record.setId(1L);
        record.setBatchNo("TEST001");
        record.setWeightKg(25.5);

        when(harvestRecordMapper.selectById(1L)).thenReturn(record);

        HarvestRecord result = harvestService.getHarvestById(1L);

        assertNotNull(result);
        assertEquals("TEST001", result.getBatchNo());
    }

    @Test
    @DisplayName("测试获取采蜜记录详情 - 不存在")
    void testGetHarvestById_NotExists() {
        when(harvestRecordMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> harvestService.getHarvestById(999L));
    }

    @Test
    @DisplayName("测试通过批次号获取采蜜记录")
    void testGetHarvestByBatchNo() {
        HarvestRecord record = new HarvestRecord();
        record.setId(1L);
        record.setBatchNo("BATCH001");

        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(record);

        HarvestRecord result = harvestService.getHarvestByBatchNo("BATCH001");

        assertNotNull(result);
        assertEquals("BATCH001", result.getBatchNo());
    }

    @Test
    @DisplayName("测试通过批次号获取采蜜记录 - 不存在")
    void testGetHarvestByBatchNo_NotExists() {
        when(harvestRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BusinessException.class, () -> harvestService.getHarvestByBatchNo("NONEXISTENT"));
    }
}
