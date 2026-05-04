package com.zqbee.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.result.Result;
import com.zqbee.entity.HarvestRecord;
import com.zqbee.service.HarvestService;
import com.zqbee.service.QualityTestService;
import com.zqbee.service.dto.HarvestRecordDTO;
import com.zqbee.service.dto.QualityTestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "采蜜记录", description = "采蜜相关接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HarvestController {

    private final HarvestService harvestService;
    private final QualityTestService qualityTestService;

    @Operation(summary = "记录采蜜")
    @PostMapping("/harvests")
    public Result<HarvestRecord> createHarvest(@Valid @RequestBody HarvestRecordDTO dto) {
        return Result.success(harvestService.createHarvest(dto));
    }

    @Operation(summary = "获取采蜜记录列表")
    @GetMapping("/harvests")
    public Result<Page<HarvestRecord>> listHarvests(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(harvestService.listHarvests(page, size));
    }

    @Operation(summary = "获取采蜜记录详情")
    @GetMapping("/harvests/{id}")
    public Result<HarvestRecord> getHarvestById(@PathVariable Long id) {
        return Result.success(harvestService.getHarvestById(id));
    }

    @Operation(summary = "录入质检")
    @PostMapping("/harvests/{batchNo}/quality-tests")
    public Result<com.zqbee.entity.QualityTest> createQualityTest(
            @PathVariable String batchNo,
            @Valid @RequestBody QualityTestDTO dto) {
        dto.setHarvestBatchNo(batchNo);
        return Result.success(qualityTestService.createQualityTest(dto));
    }

    @Operation(summary = "获取采蜜批次的质检记录")
    @GetMapping("/harvests/{batchNo}/quality-tests")
    public Result<List<com.zqbee.entity.QualityTest>> getTestsByBatchNo(@PathVariable String batchNo) {
        return Result.success(qualityTestService.getTestsByBatchNo(batchNo));
    }
}
