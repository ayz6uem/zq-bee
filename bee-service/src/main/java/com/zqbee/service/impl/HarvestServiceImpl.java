package com.zqbee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.common.util.TraceCodeGenerator;
import com.zqbee.dao.mapper.HarvestRecordMapper;
import com.zqbee.dao.mapper.HiveMapper;
import com.zqbee.entity.HarvestRecord;
import com.zqbee.entity.Hive;
import com.zqbee.entity.enums.HarvestStatus;
import com.zqbee.service.HarvestService;
import com.zqbee.service.dto.HarvestRecordDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HarvestServiceImpl implements HarvestService {

    private final HarvestRecordMapper harvestRecordMapper;
    private final HiveMapper hiveMapper;

    private static final double MAX_MOISTURE_CONTENT = 20.0;

    @Override
    @Transactional
    public HarvestRecord createHarvest(HarvestRecordDTO dto) {
        Hive hive = hiveMapper.selectById(dto.getHiveId());
        if (hive == null) {
            throw new BusinessException("蜂箱不存在");
        }

        if (isMoistureTooHigh(dto.getMoistureContent())) {
            log.warn("蜂蜜含水量超过20%，批次号: {}", dto.getBatchNo());
        }

        HarvestRecord record = new HarvestRecord();
        BeanUtils.copyProperties(dto, record);
        record.setHarvestDate(dto.getHarvestDate() != null ? dto.getHarvestDate() : LocalDate.now());
        
        if (record.getBatchNo() == null || record.getBatchNo().isEmpty()) {
            record.setBatchNo(generateUniqueBatchNo(hive.getApiaryId()));
        } else if (isBatchNoExists(record.getBatchNo())) {
            throw new BusinessException("批次号已存在");
        }
        
        record.setStatus(HarvestStatus.EXTRACTED);
        record.setMoistureTooHigh(isMoistureTooHigh(dto.getMoistureContent()));

        harvestRecordMapper.insert(record);
        return record;
    }

    @Override
    public HarvestRecord getHarvestById(Long id) {
        HarvestRecord record = harvestRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("采蜜记录不存在");
        }
        return record;
    }

    @Override
    public HarvestRecord getHarvestByBatchNo(String batchNo) {
        LambdaQueryWrapper<HarvestRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HarvestRecord::getBatchNo, batchNo);
        HarvestRecord record = harvestRecordMapper.selectOne(wrapper);
        if (record == null) {
            throw new BusinessException("采蜜批次不存在");
        }
        return record;
    }

    @Override
    public Page<HarvestRecord> listHarvests(int page, int size) {
        Page<HarvestRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<HarvestRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(HarvestRecord::getHarvestDate);
        return harvestRecordMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<HarvestRecord> getHarvestsByHive(Long hiveId) {
        LambdaQueryWrapper<HarvestRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HarvestRecord::getHiveId, hiveId)
               .orderByDesc(HarvestRecord::getHarvestDate);
        return harvestRecordMapper.selectList(wrapper);
    }

    @Override
    public boolean isMoistureTooHigh(Double moistureContent) {
        return moistureContent != null && moistureContent > MAX_MOISTURE_CONTENT;
    }

    @Override
    public boolean isBatchNoExists(String batchNo) {
        LambdaQueryWrapper<HarvestRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HarvestRecord::getBatchNo, batchNo);
        return harvestRecordMapper.selectCount(wrapper) > 0;
    }

    @Override
    public String generateUniqueBatchNo(Long apiaryId) {
        String batchNo;
        int attempts = 0;
        do {
            batchNo = TraceCodeGenerator.generateBatchNo(apiaryId);
            attempts++;
        } while (isBatchNoExists(batchNo) && attempts < 10);
        
        if (attempts >= 10) {
            throw new BusinessException("生成批次号失败，请重试");
        }
        return batchNo;
    }
}
