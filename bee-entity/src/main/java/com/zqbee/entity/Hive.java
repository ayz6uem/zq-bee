package com.zqbee.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqbee.entity.enums.HiveStatus;
import com.zqbee.entity.enums.HiveType;
import com.zqbee.entity.enums.PopulationEstimate;
import com.zqbee.entity.enums.QueenSource;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_hive")
@Schema(description = "蜂箱实体")
public class Hive {

    @TableId(type = IdType.AUTO)
    @Schema(description = "蜂箱ID")
    private Long id;

    @Schema(description = "所属蜂场ID")
    private Long apiaryId;

    @Schema(description = "蜂箱编号")
    private String hiveNo;

    @Schema(description = "蜂箱类型")
    private HiveType hiveType;

    @Schema(description = "蜂王年份")
    private Integer queenYear;

    @Schema(description = "蜂王来源")
    private QueenSource queenSource;

    @Schema(description = "蜂群强弱评估")
    private PopulationEstimate populationEstimate;

    @Schema(description = "蜂箱状态")
    private HiveStatus status;

    @Schema(description = "安装日期")
    private LocalDate installedDate;

    @Schema(description = "上次巡检时间")
    private LocalDateTime lastInspectedAt;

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
