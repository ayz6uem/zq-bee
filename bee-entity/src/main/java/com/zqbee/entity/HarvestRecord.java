package com.zqbee.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqbee.entity.enums.ExtractionMethod;
import com.zqbee.entity.enums.HarvestStatus;
import com.zqbee.entity.enums.HoneyColor;
import com.zqbee.entity.enums.HoneyType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_harvest_record")
@Schema(description = "采蜜记录实体")
public class HarvestRecord {

    @TableId(type = IdType.AUTO)
    @Schema(description = "采蜜记录ID")
    private Long id;

    @Schema(description = "蜂箱ID")
    private Long hiveId;

    @Schema(description = "采蜜日期")
    private LocalDate harvestDate;

    @Schema(description = "蜂蜜类型")
    private HoneyType honeyType;

    @Schema(description = "重量（千克）")
    private Double weightKg;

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

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @TableLogic
    @Schema(description = "逻辑删除标记")
    private Boolean deleted;
}
