package com.zqbee.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqbee.entity.enums.AlertSeverity;
import com.zqbee.entity.enums.AlertStatus;
import com.zqbee.entity.enums.AlertType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_bee_health_alert")
@Schema(description = "蜂群健康预警实体")
public class BeeHealthAlert {

    @TableId(type = IdType.AUTO)
    @Schema(description = "预警记录ID")
    private Long id;

    @Schema(description = "蜂箱ID")
    private Long hiveId;

    @Schema(description = "预警类型")
    private AlertType alertType;

    @Schema(description = "严重程度")
    private AlertSeverity severity;

    @Schema(description = "检测时间")
    private LocalDateTime detectedAt;

    @Schema(description = "解决时间")
    private LocalDateTime resolvedAt;

    @Schema(description = "预警状态")
    private AlertStatus status;

    @Schema(description = "建议处理方式")
    private String action;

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
