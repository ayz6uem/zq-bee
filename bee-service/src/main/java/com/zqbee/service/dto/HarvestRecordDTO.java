package com.zqbee.service.dto;

import com.zqbee.entity.enums.ExtractionMethod;
import com.zqbee.entity.enums.HarvestStatus;
import com.zqbee.entity.enums.HoneyColor;
import com.zqbee.entity.enums.HoneyType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "采蜜记录DTO")
public class HarvestRecordDTO {

    @Schema(description = "采蜜记录ID")
    private Long id;

    @NotNull(message = "蜂箱ID不能为空")
    @Schema(description = "蜂箱ID")
    private Long hiveId;

    @Schema(description = "采蜜日期")
    private LocalDate harvestDate;

    @Schema(description = "蜂蜜类型")
    private HoneyType honeyType;

    @DecimalMin(value = "0", message = "重量不能为负数")
    @Schema(description = "重量（千克）")
    private Double weightKg;

    @DecimalMin(value = "0", message = "含水量不能为负数")
    @DecimalMax(value = "100", message = "含水量不能超过100%")
    @Schema(description = "含水量（百分比）")
    private Double moistureContent;

    @Schema(description = "色泽")
    private HoneyColor color;

    @Schema(description = "风味描述")
    private String flavor;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "提取方式")
    private ExtractionMethod extractionMethod;

    @Schema(description = "采收状态")
    private HarvestStatus status;

    @Schema(description = "含水量是否超过20%")
    private Boolean moistureTooHigh;

    @Schema(description = "是否所有质检通过")
    private Boolean allQualityPassed;
}
