package com.zqbee.web.controller;

import com.zqbee.common.result.Result;
import com.zqbee.entity.FlowerCalendar;
import com.zqbee.service.FlowerCalendarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "花期日历", description = "花期日历相关接口")
@RestController
@RequestMapping("/api/flower-calendar")
@RequiredArgsConstructor
public class FlowerCalendarController {

    private final FlowerCalendarService flowerCalendarService;

    @Operation(summary = "获取所有花期日历")
    @GetMapping
    public Result<List<FlowerCalendar>> getAllFlowerCalendars() {
        return Result.success(flowerCalendarService.getAllFlowerCalendars());
    }

    @Operation(summary = "按月份获取花期日历")
    @GetMapping("/month/{month}")
    public Result<List<FlowerCalendar>> getFlowerCalendarsByMonth(@PathVariable Integer month) {
        return Result.success(flowerCalendarService.getFlowerCalendarsByMonth(month));
    }

    @Operation(summary = "按地区获取花期日历")
    @GetMapping("/region/{region}")
    public Result<List<FlowerCalendar>> getFlowerCalendarsByRegion(@PathVariable String region) {
        return Result.success(flowerCalendarService.getFlowerCalendarsByRegion(region));
    }

    @Operation(summary = "创建花期记录")
    @PostMapping
    public Result<FlowerCalendar> createFlowerCalendar(@RequestBody FlowerCalendar flowerCalendar) {
        return Result.success(flowerCalendarService.createFlowerCalendar(flowerCalendar));
    }

    @Operation(summary = "更新花期记录")
    @PutMapping("/{id}")
    public Result<FlowerCalendar> updateFlowerCalendar(
            @PathVariable Long id,
            @RequestBody FlowerCalendar flowerCalendar) {
        return Result.success(flowerCalendarService.updateFlowerCalendar(id, flowerCalendar));
    }

    @Operation(summary = "删除花期记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteFlowerCalendar(@PathVariable Long id) {
        flowerCalendarService.deleteFlowerCalendar(id);
        return Result.success();
    }
}
