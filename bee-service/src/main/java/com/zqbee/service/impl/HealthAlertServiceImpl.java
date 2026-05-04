package com.zqbee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.dao.mapper.BeeHealthAlertMapper;
import com.zqbee.dao.mapper.HiveMapper;
import com.zqbee.entity.BeeHealthAlert;
import com.zqbee.entity.Hive;
import com.zqbee.entity.enums.AlertSeverity;
import com.zqbee.entity.enums.AlertStatus;
import com.zqbee.entity.enums.AlertType;
import com.zqbee.entity.enums.HiveStatus;
import com.zqbee.service.HealthAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthAlertServiceImpl implements HealthAlertService {

    private final BeeHealthAlertMapper alertMapper;
    private final HiveMapper hiveMapper;

    @Override
    @Transactional
    public BeeHealthAlert createAlert(Long hiveId, AlertType alertType, AlertSeverity severity, String action) {
        Hive hive = hiveMapper.selectById(hiveId);
        if (hive == null) {
            throw new BusinessException("蜂箱不存在");
        }

        LambdaQueryWrapper<BeeHealthAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeeHealthAlert::getHiveId, hiveId)
               .eq(BeeHealthAlert::getAlertType, alertType)
               .eq(BeeHealthAlert::getStatus, AlertStatus.ACTIVE);
        
        long existingCount = alertMapper.selectCount(wrapper);
        if (existingCount > 0) {
            log.warn("蜂箱 {} 已存在相同类型的活跃预警: {}", hiveId, alertType);
            return alertMapper.selectOne(wrapper);
        }

        BeeHealthAlert alert = new BeeHealthAlert();
        alert.setHiveId(hiveId);
        alert.setAlertType(alertType);
        alert.setSeverity(severity);
        alert.setDetectedAt(LocalDateTime.now());
        alert.setStatus(AlertStatus.ACTIVE);
        alert.setAction(action != null ? action : alertType.getSuggestedAction());

        alertMapper.insert(alert);

        if (severity.isCritical()) {
            log.warn("紧急预警！蜂箱 {}: {} - {}", hiveId, alertType.getDescription(), alert.getAction());
        }

        return alert;
    }

    @Override
    public Page<BeeHealthAlert> listActiveAlerts(int page, int size) {
        Page<BeeHealthAlert> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<BeeHealthAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeeHealthAlert::getStatus, AlertStatus.ACTIVE)
               .orderByDesc(BeeHealthAlert::getDetectedAt);
        return alertMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<BeeHealthAlert> getActiveAlertsByHive(Long hiveId) {
        LambdaQueryWrapper<BeeHealthAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeeHealthAlert::getHiveId, hiveId)
               .eq(BeeHealthAlert::getStatus, AlertStatus.ACTIVE)
               .orderByDesc(BeeHealthAlert::getDetectedAt);
        return alertMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public BeeHealthAlert resolveAlert(Long id) {
        BeeHealthAlert alert = getAlertById(id);
        if (alert.getStatus() == AlertStatus.RESOLVED) {
            return alert;
        }

        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(LocalDateTime.now());
        alertMapper.updateById(alert);

        return alert;
    }

    @Override
    public BeeHealthAlert getAlertById(Long id) {
        BeeHealthAlert alert = alertMapper.selectById(id);
        if (alert == null) {
            throw new BusinessException("预警记录不存在");
        }
        return alert;
    }

    @Override
    public void checkAndCreateAlerts() {
        List<Hive> hives = hiveMapper.selectList(null);
        
        for (Hive hive : hives) {
            if (hive.getStatus() == HiveStatus.QUEENLESS) {
                createAlert(hive.getId(), AlertType.QUEENLESS, AlertSeverity.HIGH, AlertType.QUEENLESS.getSuggestedAction());
            }
            
            if (hive.getStatus() == HiveStatus.DISEASED) {
                createAlert(hive.getId(), AlertType.CHALKBROOD, AlertSeverity.HIGH, AlertType.CHALKBROOD.getSuggestedAction());
            }
        }
        
        log.info("健康预警检查完成");
    }

    @Override
    public int getActiveAlertCountByHive(Long hiveId) {
        LambdaQueryWrapper<BeeHealthAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeeHealthAlert::getHiveId, hiveId)
               .eq(BeeHealthAlert::getStatus, AlertStatus.ACTIVE);
        return Math.toIntExact(alertMapper.selectCount(wrapper));
    }
}
