package com.zqbee.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.dao.mapper.BeeHealthAlertMapper;
import com.zqbee.dao.mapper.HiveMapper;
import com.zqbee.entity.BeeHealthAlert;
import com.zqbee.entity.Hive;
import com.zqbee.entity.enums.*;
import com.zqbee.service.impl.HealthAlertServiceImpl;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("健康预警服务测试")
class HealthAlertServiceTest {

    @Mock
    private BeeHealthAlertMapper alertMapper;

    @Mock
    private HiveMapper hiveMapper;

    @InjectMocks
    private HealthAlertServiceImpl healthAlertService;

    private Hive testHive;
    private BeeHealthAlert testAlert;

    @BeforeEach
    void setUp() {
        testHive = new Hive();
        testHive.setId(1L);
        testHive.setApiaryId(1L);
        testHive.setHiveNo("H001");
        testHive.setStatus(HiveStatus.ACTIVE);

        testAlert = new BeeHealthAlert();
        testAlert.setId(1L);
        testAlert.setHiveId(1L);
        testAlert.setAlertType(AlertType.VARROA_MITE);
        testAlert.setSeverity(AlertSeverity.HIGH);
        testAlert.setStatus(AlertStatus.ACTIVE);
        testAlert.setDetectedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("测试创建预警 - 正常")
    void testCreateAlert_Normal() {
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        when(alertMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(alertMapper.insert(any(BeeHealthAlert.class))).thenReturn(1);

        BeeHealthAlert result = healthAlertService.createAlert(
                1L,
                AlertType.VARROA_MITE,
                AlertSeverity.HIGH,
                "使用杀螨剂"
        );

        assertNotNull(result);
        assertEquals(AlertType.VARROA_MITE, result.getAlertType());
        assertEquals(AlertSeverity.HIGH, result.getSeverity());
        assertEquals(AlertStatus.ACTIVE, result.getStatus());
    }

    @Test
    @DisplayName("测试创建预警 - 蜂箱不存在")
    void testCreateAlert_HiveNotExists() {
        when(hiveMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> healthAlertService.createAlert(
                999L,
                AlertType.VARROA_MITE,
                AlertSeverity.HIGH,
                "使用杀螨剂"
        ));
    }

    @Test
    @DisplayName("测试创建预警 - 已存在相同活跃预警")
    void testCreateAlert_DuplicateActiveAlert() {
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        when(alertMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(alertMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testAlert);

        BeeHealthAlert result = healthAlertService.createAlert(
                1L,
                AlertType.VARROA_MITE,
                AlertSeverity.HIGH,
                "使用杀螨剂"
        );

        assertNotNull(result);
        verify(alertMapper, never()).insert(any(BeeHealthAlert.class));
    }

    @Test
    @DisplayName("测试创建预警 - CRITICAL级别")
    void testCreateAlert_CriticalSeverity() {
        when(hiveMapper.selectById(1L)).thenReturn(testHive);
        when(alertMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(alertMapper.insert(any(BeeHealthAlert.class))).thenReturn(1);

        BeeHealthAlert result = healthAlertService.createAlert(
                1L,
                AlertType.AMERICAN_FOULBROOD,
                AlertSeverity.CRITICAL,
                "立即处理"
        );

        assertNotNull(result);
        assertTrue(result.getSeverity().isCritical());
    }

    @Test
    @DisplayName("测试解决预警")
    void testResolveAlert() {
        testAlert.setStatus(AlertStatus.ACTIVE);
        when(alertMapper.selectById(1L)).thenReturn(testAlert);
        when(alertMapper.updateById(any(BeeHealthAlert.class))).thenReturn(1);

        BeeHealthAlert result = healthAlertService.resolveAlert(1L);

        assertNotNull(result);
        assertEquals(AlertStatus.RESOLVED, result.getStatus());
        assertNotNull(result.getResolvedAt());
    }

    @Test
    @DisplayName("测试解决预警 - 已经解决")
    void testResolveAlert_AlreadyResolved() {
        testAlert.setStatus(AlertStatus.RESOLVED);
        when(alertMapper.selectById(1L)).thenReturn(testAlert);

        BeeHealthAlert result = healthAlertService.resolveAlert(1L);

        assertNotNull(result);
        assertEquals(AlertStatus.RESOLVED, result.getStatus());
        verify(alertMapper, never()).updateById(any(BeeHealthAlert.class));
    }

    @Test
    @DisplayName("测试解决预警 - 预警不存在")
    void testResolveAlert_NotExists() {
        when(alertMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> healthAlertService.resolveAlert(999L));
    }

    @Test
    @DisplayName("测试获取预警详情")
    void testGetAlertById() {
        when(alertMapper.selectById(1L)).thenReturn(testAlert);

        BeeHealthAlert result = healthAlertService.getAlertById(1L);

        assertNotNull(result);
        assertEquals(AlertType.VARROA_MITE, result.getAlertType());
    }

    @Test
    @DisplayName("测试获取预警详情 - 不存在")
    void testGetAlertById_NotExists() {
        when(alertMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> healthAlertService.getAlertById(999L));
    }

    @Test
    @DisplayName("测试获取蜂箱活跃预警列表")
    void testGetActiveAlertsByHive() {
        BeeHealthAlert alert1 = new BeeHealthAlert();
        alert1.setAlertType(AlertType.VARROA_MITE);

        BeeHealthAlert alert2 = new BeeHealthAlert();
        alert2.setAlertType(AlertType.WAX_MOTH);

        when(alertMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(alert1, alert2));

        List<BeeHealthAlert> results = healthAlertService.getActiveAlertsByHive(1L);

        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("测试获取蜂箱活跃预警数量")
    void testGetActiveAlertCountByHive() {
        when(alertMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(3L);

        int count = healthAlertService.getActiveAlertCountByHive(1L);

        assertEquals(3, count);
    }

    @Test
    @DisplayName("测试健康预警检查 - 失王蜂箱")
    void testCheckAndCreateAlerts_Queenless() {
        Hive queenlessHive = new Hive();
        queenlessHive.setId(2L);
        queenlessHive.setStatus(HiveStatus.QUEENLESS);

        when(hiveMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testHive, queenlessHive));
        when(hiveMapper.selectById(2L)).thenReturn(queenlessHive);
        when(alertMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(alertMapper.insert(any(BeeHealthAlert.class))).thenReturn(1);

        healthAlertService.checkAndCreateAlerts();

        verify(alertMapper, atLeastOnce()).insert(any(BeeHealthAlert.class));
    }

    @Test
    @DisplayName("测试健康预警检查 - 患病蜂箱")
    void testCheckAndCreateAlerts_Diseased() {
        Hive diseasedHive = new Hive();
        diseasedHive.setId(3L);
        diseasedHive.setStatus(HiveStatus.DISEASED);

        when(hiveMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testHive, diseasedHive));
        when(hiveMapper.selectById(3L)).thenReturn(diseasedHive);
        when(alertMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(alertMapper.insert(any(BeeHealthAlert.class))).thenReturn(1);

        healthAlertService.checkAndCreateAlerts();

        verify(alertMapper, atLeastOnce()).insert(any(BeeHealthAlert.class));
    }

    @Test
    @DisplayName("测试健康预警检查 - 正常蜂箱")
    void testCheckAndCreateAlerts_Normal() {
        when(hiveMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(testHive));

        healthAlertService.checkAndCreateAlerts();

        verify(alertMapper, never()).insert(any(BeeHealthAlert.class));
    }
}
