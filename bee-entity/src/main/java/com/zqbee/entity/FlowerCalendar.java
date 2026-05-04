package com.zqbee.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqbee.entity.enums.NectarQuality;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_flower_calendar")
@Schema(description = "花期日历实体")
public class FlowerCalendar {

    @TableId(type = IdType.AUTO)
    @Schema(description = "花期记录ID")
    private Long id;

    @Schema(description = "地区")
    private String region;

    @Schema(description = "花种名称")
    private String flowerName;

    @Schema(description = "开始月份（1-12）")
    private Integer startMonth;

    @Schema(description = "结束月份（1-12）")
    private Integer endMonth;

    @Schema(description = "花蜜质量")
    private NectarQuality nectarQuality;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "转场建议")
    private String tips;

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
