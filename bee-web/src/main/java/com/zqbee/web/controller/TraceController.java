package com.zqbee.web.controller;

import com.zqbee.common.result.Result;
import com.zqbee.service.TraceService;
import com.zqbee.service.dto.TraceInfoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "溯源查询", description = "蜂蜜溯源相关接口")
@RestController
@RequestMapping("/api/trace")
@RequiredArgsConstructor
public class TraceController {

    private final TraceService traceService;

    @Operation(summary = "溯源查询（消费者扫码溯源页）")
    @GetMapping("/{traceCode}")
    public Result<TraceInfoDTO> getTraceInfo(@PathVariable String traceCode) {
        return Result.success(traceService.getTraceInfo(traceCode));
    }
}
