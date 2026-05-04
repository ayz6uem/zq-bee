package com.zqbee.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.result.Result;
import com.zqbee.entity.Apiary;
import com.zqbee.service.ApiaryService;
import com.zqbee.service.HiveService;
import com.zqbee.service.dto.ApiaryDTO;
import com.zqbee.service.dto.HiveDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "蜂场管理", description = "蜂场相关接口")
@RestController
@RequestMapping("/api/apiaries")
@RequiredArgsConstructor
public class ApiaryController {

    private final ApiaryService apiaryService;
    private final HiveService hiveService;

    @Operation(summary = "创建蜂场")
    @PostMapping
    public Result<Apiary> createApiary(@Valid @RequestBody ApiaryDTO dto) {
        return Result.success(apiaryService.createApiary(dto));
    }

    @Operation(summary = "获取蜂场列表")
    @GetMapping
    public Result<Page<Apiary>> listApiaries(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long beekeeperId) {
        return Result.success(apiaryService.listApiaries(page, size, beekeeperId));
    }

    @Operation(summary = "获取蜂场详情")
    @GetMapping("/{id}")
    public Result<Apiary> getApiaryById(@PathVariable Long id) {
        return Result.success(apiaryService.getApiaryById(id));
    }

    @Operation(summary = "更新蜂场信息")
    @PutMapping("/{id}")
    public Result<Apiary> updateApiary(@PathVariable Long id, @Valid @RequestBody ApiaryDTO dto) {
        return Result.success(apiaryService.updateApiary(id, dto));
    }

    @Operation(summary = "删除蜂场")
    @DeleteMapping("/{id}")
    public Result<Void> deleteApiary(@PathVariable Long id) {
        apiaryService.deleteApiary(id);
        return Result.success();
    }

    @Operation(summary = "获取蜂场带位置信息列表（用于地图展示）")
    @GetMapping("/with-location")
    public Result<List<Apiary>> getApiariesWithLocation() {
        return Result.success(apiaryService.getApiariesWithLocation());
    }

    @Operation(summary = "获取蜂场下的蜂箱列表（含健康状态）")
    @GetMapping("/{id}/hives")
    public Result<List<HiveDTO>> listHivesWithHealthStatus(@PathVariable Long id) {
        return Result.success(hiveService.listHivesWithHealthStatus(id));
    }
}
