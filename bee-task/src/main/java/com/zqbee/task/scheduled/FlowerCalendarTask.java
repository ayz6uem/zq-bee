package com.zqbee.task.scheduled;

import com.zqbee.service.FlowerCalendarService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlowerCalendarTask {

    private final FlowerCalendarService flowerCalendarService;

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkUpcomingFlowering() {
        log.info("开始执行花期提醒定时任务...");
        try {
            flowerCalendarService.checkUpcomingFlowering();
            log.info("花期提醒定时任务执行完成");
        } catch (Exception e) {
            log.error("花期提醒定时任务执行失败", e);
        }
    }
}
