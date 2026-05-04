package com.zqbee.web.controller;

import com.zqbee.common.result.Result;
import com.zqbee.service.StatisticsService;
import com.zqbee.service.dto.StatisticsDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Tag(name = "数据统计", description = "数据统计相关接口")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "获取数据统计")
    @GetMapping
    public Result<StatisticsDTO> getStatistics() {
        return Result.success(statisticsService.getStatistics());
    }

    @Operation(summary = "导出统计报表")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportStatistics() {
        byte[] data = statisticsService.exportStatistics();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        String fileName = URLEncoder.encode("蜜蜂养殖统计报表.xlsx", StandardCharsets.UTF_8);
        headers.setContentDispositionFormData("attachment", fileName);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }
}
