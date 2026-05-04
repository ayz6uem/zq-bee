package com.zqbee.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.result.Result;
import com.zqbee.entity.BeeHealthAlert;
import com.zqbee.service.HealthAlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "健康预警", description = "蜂群健康预警相关接口")
@RestController
@RequestMapping("/api/health-alerts")
@RequiredArgsConstructor
public class HealthAlertController {

    private final HealthAlertService healthAlertService;

    @Operation(summary = "获取活跃预警列表")
    @GetMapping
    public Result<Page<BeeHealthAlert>> listActiveAlerts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(healthAlertService.listActiveAlerts(page, size));
    }

    @Operation(summary = "获取蜂箱的活跃预警列表")
    @GetMapping("/hive/{hiveId}")
    public Result<List<BeeHealthAlert>> getActiveAlertsByHive(@PathVariable Long hiveId) {
        return Result.success(healthAlertService.getActiveAlertsByHive(hiveId));
    }

    @Operation(summary = "处理预警（标记为已解决）")
    @PutMapping("/{id}/resolve")
    public Result<BeeHealthAlert> resolveAlert(@PathVariable Long id) {
        return Result.success(healthAlertService.resolveAlert(id));
    }

    @Operation(summary = "获取预警详情")
    @GetMapping("/{id}")
    public Result<BeeHealthAlert> getAlertById(@PathVariable Long id) {
        return Result.success(healthAlertService.getAlertById(id));
    }
}
