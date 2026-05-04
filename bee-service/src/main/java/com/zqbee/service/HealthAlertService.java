package com.zqbee.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.entity.BeeHealthAlert;
import com.zqbee.entity.enums.AlertSeverity;
import com.zqbee.entity.enums.AlertType;

import java.util.List;

public interface HealthAlertService {

    BeeHealthAlert createAlert(Long hiveId, AlertType alertType, AlertSeverity severity, String action);

    Page<BeeHealthAlert> listActiveAlerts(int page, int size);

    List<BeeHealthAlert> getActiveAlertsByHive(Long hiveId);

    BeeHealthAlert resolveAlert(Long id);

    BeeHealthAlert getAlertById(Long id);

    void checkAndCreateAlerts();

    int getActiveAlertCountByHive(Long hiveId);
}
