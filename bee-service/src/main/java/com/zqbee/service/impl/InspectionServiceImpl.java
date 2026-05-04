package com.zqbee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.common.util.JsonUtil;
import com.zqbee.dao.mapper.BeeHealthAlertMapper;
import com.zqbee.dao.mapper.HiveMapper;
import com.zqbee.dao.mapper.InspectionRecordMapper;
import com.zqbee.entity.Hive;
import com.zqbee.entity.InspectionRecord;
import com.zqbee.entity.enums.*;
import com.zqbee.service.HealthAlertService;
import com.zqbee.service.InspectionService;
import com.zqbee.service.dto.InspectionRecordDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InspectionServiceImpl implements InspectionService {

    private final InspectionRecordMapper inspectionRecordMapper;
    private final HiveMapper hiveMapper;
    private final BeeHealthAlertMapper beeHealthAlertMapper;
    private final HealthAlertService healthAlertService;

    private static final int INSPECTION_OVERDUE_DAYS = 14;

    @Override
    @Transactional
    public InspectionRecord submitInspection(InspectionRecordDTO dto) {
        Hive hive = hiveMapper.selectById(dto.getHiveId());
        if (hive == null) {
            throw new BusinessException("蜂箱不存在");
        }

        InspectionRecord record = new InspectionRecord();
        BeanUtils.copyProperties(dto, record);
        record.setInspectionDate(dto.getInspectionDate() != null ? dto.getInspectionDate() : LocalDate.now());
        
        if (dto.getPests() != null) {
            record.setPests(JsonUtil.toJsonString(dto.getPests()));
        }
        if (dto.getActionTaken() != null) {
            record.setActionTaken(JsonUtil.toJsonString(dto.getActionTaken()));
        }
        if (dto.getImages() != null) {
            record.setImages(JsonUtil.toJsonString(dto.getImages()));
        }
        
        if (record.getNextInspectionDate() == null) {
            record.setNextInspectionDate(LocalDate.now().plusDays(INSPECTION_OVERDUE_DAYS));
        }

        inspectionRecordMapper.insert(record);

        hive.setLastInspectedAt(LocalDateTime.now());
        hiveMapper.updateById(hive);

        processPestsAndAlerts(hive.getId(), dto.getPests());

        return record;
    }

    @Override
    @Transactional
    public InspectionRecord submitQuickInspection(InspectionRecordDTO dto) {
        dto.setQuickMode(true);
        
        if (dto.getQueenSeen() == null) {
            dto.setQueenSeen(QueenSeen.NOT_CHECKED);
        }
        if (dto.getBroodPattern() == null) {
            dto.setBroodPattern(BroodPattern.SOLID);
        }
        if (dto.getHoneyStores() == null) {
            dto.setHoneyStores(HoneyStores.MODERATE);
        }
        if (dto.getQueenCells() == null) {
            dto.setQueenCells(QueenCells.ABSENT);
        }
        if (dto.getTemperament() == null) {
            dto.setTemperament(Temperament.NORMAL);
        }
        if (dto.getFeedRequired() == null) {
            dto.setFeedRequired(YesNo.NO);
        }

        return submitInspection(dto);
    }

    @Override
    public Page<InspectionRecord> listInspectionsByHive(Long hiveId, int page, int size) {
        Page<InspectionRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<InspectionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionRecord::getHiveId, hiveId)
               .orderByDesc(InspectionRecord::getInspectionDate);
        return inspectionRecordMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public InspectionRecord getInspectionById(Long id) {
        InspectionRecord record = inspectionRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("巡检记录不存在");
        }
        return record;
    }

    @Override
    public List<InspectionRecord> getRecentInspections(Long hiveId, int limit) {
        LambdaQueryWrapper<InspectionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionRecord::getHiveId, hiveId)
               .orderByDesc(InspectionRecord::getInspectionDate)
               .last("LIMIT " + limit);
        return inspectionRecordMapper.selectList(wrapper);
    }

    @Override
    public void checkInspectionOverdue() {
        LocalDateTime overdueThreshold = LocalDateTime.now().minusDays(INSPECTION_OVERDUE_DAYS);
        
        LambdaQueryWrapper<Hive> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.isNull(Hive::getLastInspectedAt)
                       .or().lt(Hive::getLastInspectedAt, overdueThreshold))
               .eq(Hive::getStatus, HiveStatus.ACTIVE);
        
        List<Hive> overdueHives = hiveMapper.selectList(wrapper);
        
        for (Hive hive : overdueHives) {
            LambdaQueryWrapper<com.zqbee.entity.BeeHealthAlert> alertWrapper = new LambdaQueryWrapper<>();
            alertWrapper.eq(com.zqbee.entity.BeeHealthAlert::getHiveId, hive.getId())
                       .eq(com.zqbee.entity.BeeHealthAlert::getAlertType, AlertType.INSPECTION_OVERDUE)
                       .eq(com.zqbee.entity.BeeHealthAlert::getStatus, AlertStatus.ACTIVE);
            
            long existingCount = beeHealthAlertMapper.selectCount(alertWrapper);
            if (existingCount == 0) {
                healthAlertService.createAlert(
                        hive.getId(),
                        AlertType.INSPECTION_OVERDUE,
                        AlertSeverity.MEDIUM,
                        AlertType.INSPECTION_OVERDUE.getSuggestedAction()
                );
            }
        }
        
        log.info("巡检逾期检查完成，发现 {} 个逾期蜂箱", overdueHives.size());
    }

    private void processPestsAndAlerts(Long hiveId, List<String> pests) {
        if (pests == null || pests.isEmpty()) {
            return;
        }

        for (String pest : pests) {
            AlertType alertType = mapPestToAlertType(pest);
            if (alertType != null) {
                AlertSeverity severity = getSeverityForPest(pest);
                healthAlertService.createAlert(
                        hiveId,
                        alertType,
                        severity,
                        alertType.getSuggestedAction()
                );
            }
        }
    }

    private AlertType mapPestToAlertType(String pest) {
        return switch (pest.toUpperCase()) {
            case "VARROA_MITE", "瓦螨" -> AlertType.VARROA_MITE;
            case "WAX_MOTH", "巢虫" -> AlertType.WAX_MOTH;
            case "CHALKBROOD", "白垩病" -> AlertType.CHALKBROOD;
            case "AMERICAN_FOULBROOD", "美洲幼虫腐臭病" -> AlertType.AMERICAN_FOULBROOD;
            default -> null;
        };
    }

    private AlertSeverity getSeverityForPest(String pest) {
        return switch (pest.toUpperCase()) {
            case "AMERICAN_FOULBROOD", "美洲幼虫腐臭病" -> AlertSeverity.CRITICAL;
            case "VARROA_MITE", "瓦螨", "CHALKBROOD", "白垩病" -> AlertSeverity.HIGH;
            default -> AlertSeverity.MEDIUM;
        };
    }
}
