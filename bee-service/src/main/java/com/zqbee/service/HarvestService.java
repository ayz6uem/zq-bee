package com.zqbee.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.entity.HarvestRecord;
import com.zqbee.service.dto.HarvestRecordDTO;

import java.util.List;

public interface HarvestService {

    HarvestRecord createHarvest(HarvestRecordDTO dto);

    HarvestRecord getHarvestById(Long id);

    HarvestRecord getHarvestByBatchNo(String batchNo);

    Page<HarvestRecord> listHarvests(int page, int size);

    List<HarvestRecord> getHarvestsByHive(Long hiveId);

    boolean isMoistureTooHigh(Double moistureContent);

    boolean isBatchNoExists(String batchNo);

    String generateUniqueBatchNo(Long apiaryId);
}
