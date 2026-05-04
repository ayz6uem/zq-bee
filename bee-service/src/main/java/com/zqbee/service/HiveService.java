package com.zqbee.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.entity.Hive;
import com.zqbee.service.dto.HiveDTO;
import com.zqbee.service.dto.HiveHealthDashboardDTO;

import java.util.List;

public interface HiveService {

    Hive createHive(Long apiaryId, HiveDTO dto);

    Hive getHiveById(Long id);

    Page<Hive> listHivesByApiary(Long apiaryId, int page, int size);

    List<HiveDTO> listHivesWithHealthStatus(Long apiaryId);

    Hive updateHive(Long id, HiveDTO dto);

    void deleteHive(Long id);

    HiveHealthDashboardDTO getHealthDashboard();

    boolean isInspectionOverdue(Hive hive);

    boolean isQueenTooOld(Hive hive);

    String getHealthColor(Hive hive);
}
