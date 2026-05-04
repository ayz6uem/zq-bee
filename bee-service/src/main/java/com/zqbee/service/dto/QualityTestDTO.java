package com.zqbee.service.dto;

import com.zqbee.entity.enums.TestType;
import com.zqbee.entity.enums.YesNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "质检记录DTO")
public class QualityTestDTO {

    @Schema(description = "质检记录ID")
    private Long id;

    @NotBlank(message = "采蜜批次号不能为空")
    @Schema(description = "采蜜批次号")
    private String harvestBatchNo;

    @NotNull(message = "检测类型不能为空")
    @Schema(description = "检测类型")
    private TestType testType;

    @NotBlank(message = "检测结果不能为空")
    @Schema(description = "检测结果值")
    private String result;

    @Schema(description = "对应标准值")
    private String standard;

    @Schema(description = "是否合格")
    private YesNo passed;

    @Schema(description = "检测机构名称")
    private String labName;

    @Schema(description = "检测时间")
    private LocalDateTime testedAt;

    @Schema(description = "检测报告URL")
    private String reportUrl;
}
