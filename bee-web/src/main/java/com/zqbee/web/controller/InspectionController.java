package com.zqbee.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.result.Result;
import com.zqbee.entity.InspectionRecord;
import com.zqbee.service.InspectionService;
import com.zqbee.service.dto.InspectionRecordDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "巡检管理", description = "巡检相关接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionService inspectionService;

    @Operation(summary = "提交巡检记录（完整模式）")
    @PostMapping("/hives/{hiveId}/inspections")
    public Result<InspectionRecord> submitInspection(
            @PathVariable Long hiveId,
            @Valid @RequestBody InspectionRecordDTO dto) {
        dto.setHiveId(hiveId);
        return Result.success(inspectionService.submitInspection(dto));
    }

    @Operation(summary = "提交巡检记录（快速模式）")
    @PostMapping("/hives/{hiveId}/inspections/quick")
    public Result<InspectionRecord> submitQuickInspection(
            @PathVariable Long hiveId,
            @Valid @RequestBody InspectionRecordDTO dto) {
        dto.setHiveId(hiveId);
        return Result.success(inspectionService.submitQuickInspection(dto));
    }

    @Operation(summary = "获取巡检记录详情")
    @GetMapping("/inspections/{id}")
    public Result<InspectionRecord> getInspectionById(@PathVariable Long id) {
        return Result.success(inspectionService.getInspectionById(id));
    }
}
