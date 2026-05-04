package com.zqbee.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.entity.InspectionRecord;
import com.zqbee.service.dto.InspectionRecordDTO;

import java.util.List;

public interface InspectionService {

    InspectionRecord submitInspection(InspectionRecordDTO dto);

    InspectionRecord submitQuickInspection(InspectionRecordDTO dto);

    Page<InspectionRecord> listInspectionsByHive(Long hiveId, int page, int size);

    InspectionRecord getInspectionById(Long id);

    List<InspectionRecord> getRecentInspections(Long hiveId, int limit);

    void checkInspectionOverdue();
}
