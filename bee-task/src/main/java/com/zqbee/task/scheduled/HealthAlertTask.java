package com.zqbee.task.scheduled;

import com.zqbee.service.HealthAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HealthAlertTask {

    private final HealthAlertService healthAlertService;

    @Scheduled(cron = "0 30 8 * * ?")
    public void checkHealthAlerts() {
        log.info("开始执行蜂群健康预警检查定时任务...");
        try {
            healthAlertService.checkAndCreateAlerts();
            log.info("蜂群健康预警检查定时任务执行完成");
        } catch (Exception e) {
            log.error("蜂群健康预警检查定时任务执行失败", e);
        }
    }
}
