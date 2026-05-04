package com.zqbee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.dao.mapper.ApiaryMapper;
import com.zqbee.dao.mapper.BeeHealthAlertMapper;
import com.zqbee.dao.mapper.HiveMapper;
import com.zqbee.entity.Apiary;
import com.zqbee.entity.Hive;
import com.zqbee.entity.enums.HiveStatus;
import com.zqbee.service.impl.HiveServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("蜂箱服务测试")
class HiveServiceTest {

    @Mock
    private HiveMapper hiveMapper;

    @Mock
    private ApiaryMapper apiaryMapper;

    @Mock
    private HealthAlertService healthAlertService;

    @InjectMocks
    private HiveServiceImpl hiveService;

    private Hive testHive;

    @BeforeEach
    void setUp() {
        testHive = new Hive();
        testHive.setId(1L);
        testHive.setApiaryId(1L);
        testHive.setHiveNo("H001");
        testHive.setStatus(HiveStatus.ACTIVE);
    }

    @Test
    @DisplayName("测试巡检逾期检查 - 超过14天未巡检")
    void testIsInspectionOverdue_True() {
        testHive.setLastInspectedAt(LocalDateTime.now().minusDays(15));
        assertTrue(hiveService.isInspectionOverdue(testHive));
    }

    @Test
    @DisplayName("测试巡检逾期检查 - 未超过14天")
    void testIsInspectionOverdue_False() {
        testHive.setLastInspectedAt(LocalDateTime.now().minusDays(10));
        assertFalse(hiveService.isInspectionOverdue(testHive));
    }

    @Test
    @DisplayName("测试巡检逾期检查 - 从未巡检过")
    void testIsInspectionOverdue_Null() {
        testHive.setLastInspectedAt(null);
        assertTrue(hiveService.isInspectionOverdue(testHive));
    }

    @Test
    @DisplayName("测试蜂王年龄检查 - 超过2年")
    void testIsQueenTooOld_True() {
        int currentYear = Year.now().getValue();
        testHive.setQueenYear(currentYear - 3);
        assertTrue(hiveService.isQueenTooOld(testHive));
    }

    @Test
    @DisplayName("测试蜂王年龄检查 - 未超过2年")
    void testIsQueenTooOld_False() {
        int currentYear = Year.now().getValue();
        testHive.setQueenYear(currentYear - 1);
        assertFalse(hiveService.isQueenTooOld(testHive));
    }

    @Test
    @DisplayName("测试蜂王年龄检查 - 未设置蜂王年份")
    void testIsQueenTooOld_Null() {
        testHive.setQueenYear(null);
        assertFalse(hiveService.isQueenTooOld(testHive));
    }

    @Test
    @DisplayName("测试健康状态颜色 - 正常蜂箱")
    void testGetHealthColor_Green() {
        testHive.setStatus(HiveStatus.ACTIVE);
        testHive.setLastInspectedAt(LocalDateTime.now().minusDays(5));
        testHive.setQueenYear(Year.now().getValue());
        assertEquals("GREEN", hiveService.getHealthColor(testHive));
    }

    @Test
    @DisplayName("测试健康状态颜色 - 需要关注的蜂箱（逾期巡检）")
    void testGetHealthColor_Yellow_Overdue() {
        testHive.setStatus(HiveStatus.ACTIVE);
        testHive.setLastInspectedAt(LocalDateTime.now().minusDays(20));
        assertEquals("YELLOW", hiveService.getHealthColor(testHive));
    }

    @Test
    @DisplayName("测试健康状态颜色 - 需要关注的蜂箱（蜂王老化）")
    void testGetHealthColor_Yellow_OldQueen() {
        testHive.setStatus(HiveStatus.ACTIVE);
        testHive.setLastInspectedAt(LocalDateTime.now().minusDays(5));
        testHive.setQueenYear(Year.now().getValue() - 3);
        assertEquals("YELLOW", hiveService.getHealthColor(testHive));
    }

    @Test
    @DisplayName("测试健康状态颜色 - 异常蜂箱（死群）")
    void testGetHealthColor_Red_Dead() {
        testHive.setStatus(HiveStatus.DEAD);
        assertEquals("RED", hiveService.getHealthColor(testHive));
    }

    @Test
    @DisplayName("测试健康状态颜色 - 异常蜂箱（患病）")
    void testGetHealthColor_Red_Diseased() {
        testHive.setStatus(HiveStatus.DISEASED);
        assertEquals("RED", hiveService.getHealthColor(testHive));
    }

    @Test
    @DisplayName("测试获取蜂箱详情 - 存在")
    void testGetHiveById_Exists() {
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        Hive result = hiveService.getHiveById(1L);
        assertNotNull(result);
        assertEquals("H001", result.getHiveNo());
    }

    @Test
    @DisplayName("测试获取蜂箱详情 - 不存在")
    void testGetHiveById_NotExists() {
        when(hiveMapper.selectById(999L)).thenReturn(null);
        assertThrows(RuntimeException.class, () -> hiveService.getHiveById(999L));
    }

    @Test
    @DisplayName("测试获取蜂箱列表带健康状态")
    void testListHivesWithHealthStatus() {
        Hive hive1 = new Hive();
        hive1.setId(1L);
        hive1.setApiaryId(1L);
        hive1.setStatus(HiveStatus.ACTIVE);
        hive1.setLastInspectedAt(LocalDateTime.now().minusDays(5));

        Hive hive2 = new Hive();
        hive2.setId(2L);
        hive2.setApiaryId(1L);
        hive2.setStatus(HiveStatus.ACTIVE);
        hive2.setLastInspectedAt(LocalDateTime.now().minusDays(20));

        List<Hive> hives = Arrays.asList(hive1, hive2);
        when(hiveMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(hives);

        var result = hiveService.listHivesWithHealthStatus(1L);
        assertEquals(2, result.size());
        assertEquals("GREEN", result.get(0).getHealthColor());
        assertEquals("YELLOW", result.get(1).getHealthColor());
    }
}
