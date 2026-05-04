package com.zqbee.task.scheduled;

import com.zqbee.service.InspectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InspectionOverdueTask {

    private final InspectionService inspectionService;

    @Scheduled(cron = "0 0 8 * * ?")
    public void checkInspectionOverdue() {
        log.info("开始执行巡检逾期检查定时任务...");
        try {
            inspectionService.checkInspectionOverdue();
            log.info("巡检逾期检查定时任务执行完成");
        } catch (Exception e) {
            log.error("巡检逾期检查定时任务执行失败", e);
        }
    }
}
