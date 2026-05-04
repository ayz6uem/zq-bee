package com.zqbee.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqbee.entity.enums.TestType;
import com.zqbee.entity.enums.YesNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_quality_test")
@Schema(description = "质检记录实体")
public class QualityTest {

    @TableId(type = IdType.AUTO)
    @Schema(description = "质检记录ID")
    private Long id;

    @Schema(description = "采蜜批次号")
    private String harvestBatchNo;

    @Schema(description = "检测类型")
    private TestType testType;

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
