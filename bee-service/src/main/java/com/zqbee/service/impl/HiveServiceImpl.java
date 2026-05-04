package com.zqbee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.common.util.JsonUtil;
import com.zqbee.dao.mapper.ApiaryMapper;
import com.zqbee.dao.mapper.HiveMapper;
import com.zqbee.entity.Apiary;
import com.zqbee.entity.Hive;
import com.zqbee.entity.enums.HiveStatus;
import com.zqbee.service.HealthAlertService;
import com.zqbee.service.HiveService;
import com.zqbee.service.dto.HiveDTO;
import com.zqbee.service.dto.HiveHealthDashboardDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HiveServiceImpl implements HiveService {

    private final HiveMapper hiveMapper;
    private final ApiaryMapper apiaryMapper;
    private final HealthAlertService healthAlertService;

    private static final int INSPECTION_OVERDUE_DAYS = 14;
    private static final int QUEEN_MAX_YEARS = 2;

    @Override
    @Transactional
    public Hive createHive(Long apiaryId, HiveDTO dto) {
        Apiary apiary = apiaryMapper.selectById(apiaryId);
        if (apiary == null) {
            throw new BusinessException("蜂场不存在");
        }

        Hive hive = new Hive();
        BeanUtils.copyProperties(dto, hive);
        hive.setApiaryId(apiaryId);
        hive.setStatus(HiveStatus.ACTIVE);
        
        hiveMapper.insert(hive);
        
        apiary.setHiveCount(apiary.getHiveCount() == null ? 1 : apiary.getHiveCount() + 1);
        apiaryMapper.updateById(apiary);
        
        return hive;
    }

    @Override
    public Hive getHiveById(Long id) {
        Hive hive = hiveMapper.selectById(id);
        if (hive == null) {
            throw new BusinessException("蜂箱不存在");
        }
        return hive;
    }

    @Override
    public Page<Hive> listHivesByApiary(Long apiaryId, int page, int size) {
        Page<Hive> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Hive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hive::getApiaryId, apiaryId)
               .orderByDesc(Hive::getCreatedAt);
        return hiveMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<HiveDTO> listHivesWithHealthStatus(Long apiaryId) {
        LambdaQueryWrapper<Hive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hive::getApiaryId, apiaryId);
        List<Hive> hives = hiveMapper.selectList(wrapper);
        
        List<HiveDTO> dtoList = new ArrayList<>();
        for (Hive hive : hives) {
            HiveDTO dto = convertToDTO(hive);
            dtoList.add(dto);
        }
        return dtoList;
    }

    @Override
    @Transactional
    public Hive updateHive(Long id, HiveDTO dto) {
        Hive hive = getHiveById(id);
        BeanUtils.copyProperties(dto, hive, "id", "apiaryId", "createdAt");
        hiveMapper.updateById(hive);
        return hive;
    }

    @Override
    @Transactional
    public void deleteHive(Long id) {
        Hive hive = getHiveById(id);
        hiveMapper.deleteById(id);
        
        Apiary apiary = apiaryMapper.selectById(hive.getApiaryId());
        if (apiary != null && apiary.getHiveCount() != null && apiary.getHiveCount() > 0) {
            apiary.setHiveCount(apiary.getHiveCount() - 1);
            apiaryMapper.updateById(apiary);
        }
    }

    @Override
    public HiveHealthDashboardDTO getHealthDashboard() {
        List<Hive> allHives = hiveMapper.selectList(null);
        
        HiveHealthDashboardDTO dashboard = new HiveHealthDashboardDTO();
        dashboard.setTotalHives(allHives.size());
        
        int healthyCount = 0;
        int attentionCount = 0;
        int abnormalCount = 0;
        int overdueCount = 0;
        int oldQueenCount = 0;
        
        List<HiveHealthDashboardDTO.HiveHealthItem> items = new ArrayList<>();
        
        for (Hive hive : allHives) {
            HiveHealthDashboardDTO.HiveHealthItem item = new HiveHealthDashboardDTO.HiveHealthItem();
            item.setHiveId(hive.getId());
            item.setHiveNo(hive.getHiveNo());
            item.setApiaryId(hive.getApiaryId());
            
            Apiary apiary = apiaryMapper.selectById(hive.getApiaryId());
            if (apiary != null) {
                item.setApiaryName(apiary.getName());
            }
            
            boolean overdue = isInspectionOverdue(hive);
            boolean queenTooOld = isQueenTooOld(hive);
            String healthColor = getHealthColor(hive);
            int activeAlerts = healthAlertService.getActiveAlertCountByHive(hive.getId());
            
            item.setInspectionOverdue(overdue);
            item.setQueenTooOld(queenTooOld);
            item.setHealthColor(healthColor);
            item.setStatus(hive.getStatus() != null ? hive.getStatus().getCode() : "UNKNOWN");
            item.setActiveAlertCount(activeAlerts);
            
            items.add(item);
            
            if ("GREEN".equals(healthColor)) {
                healthyCount++;
            } else if ("YELLOW".equals(healthColor)) {
                attentionCount++;
            } else {
                abnormalCount++;
            }
            
            if (overdue) {
                overdueCount++;
            }
            if (queenTooOld) {
                oldQueenCount++;
            }
        }
        
        dashboard.setHealthyCount(healthyCount);
        dashboard.setAttentionCount(attentionCount);
        dashboard.setAbnormalCount(abnormalCount);
        dashboard.setOverdueInspectionCount(overdueCount);
        dashboard.setOldQueenCount(oldQueenCount);
        dashboard.setHiveHealthItems(items);
        
        return dashboard;
    }

    @Override
    public boolean isInspectionOverdue(Hive hive) {
        if (hive.getLastInspectedAt() == null) {
            return true;
        }
        return hive.getLastInspectedAt().plusDays(INSPECTION_OVERDUE_DAYS).isBefore(LocalDateTime.now());
    }

    @Override
    public boolean isQueenTooOld(Hive hive) {
        if (hive.getQueenYear() == null) {
            return false;
        }
        int currentYear = Year.now().getValue();
        return (currentYear - hive.getQueenYear()) > QUEEN_MAX_YEARS;
    }

    @Override
    public String getHealthColor(Hive hive) {
        if (hive.getStatus() == HiveStatus.DEAD || hive.getStatus() == HiveStatus.DISEASED) {
            return "RED";
        }
        
        if (hive.getStatus() == HiveStatus.QUEENLESS || 
            isInspectionOverdue(hive) || 
            isQueenTooOld(hive)) {
            return "YELLOW";
        }
        
        return "GREEN";
    }

    private HiveDTO convertToDTO(Hive hive) {
        HiveDTO dto = new HiveDTO();
        BeanUtils.copyProperties(hive, dto);
        dto.setInspectionOverdue(isInspectionOverdue(hive));
        dto.setQueenTooOld(isQueenTooOld(hive));
        dto.setHealthColor(getHealthColor(hive));
        return dto;
    }
}
