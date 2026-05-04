package com.zqbee.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.result.Result;
import com.zqbee.entity.Hive;
import com.zqbee.service.HiveService;
import com.zqbee.service.InspectionService;
import com.zqbee.service.dto.HiveDTO;
import com.zqbee.service.dto.HiveHealthDashboardDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "蜂箱管理", description = "蜂箱相关接口")
@RestController
@RequestMapping("/api/hives")
@RequiredArgsConstructor
public class HiveController {

    private final HiveService hiveService;
    private final InspectionService inspectionService;

    @Operation(summary = "获取蜂箱详情")
    @GetMapping("/{id}")
    public Result<Hive> getHiveById(@PathVariable Long id) {
        return Result.success(hiveService.getHiveById(id));
    }

    @Operation(summary = "更新蜂箱信息")
    @PutMapping("/{id}")
    public Result<Hive> updateHive(@PathVariable Long id, @Valid @RequestBody HiveDTO dto) {
        return Result.success(hiveService.updateHive(id, dto));
    }

    @Operation(summary = "删除蜂箱")
    @DeleteMapping("/{id}")
    public Result<Void> deleteHive(@PathVariable Long id) {
        hiveService.deleteHive(id);
        return Result.success();
    }

    @Operation(summary = "蜂箱健康看板")
    @GetMapping("/health-dashboard")
    public Result<HiveHealthDashboardDTO> getHealthDashboard() {
        return Result.success(hiveService.getHealthDashboard());
    }

    @Operation(summary = "获取蜂箱巡检历史")
    @GetMapping("/{id}/inspections")
    public Result<Page<com.zqbee.entity.InspectionRecord>> listInspections(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(inspectionService.listInspectionsByHive(id, page, size));
    }
}
