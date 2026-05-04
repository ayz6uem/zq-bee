package com.zqbee.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqbee.entity.enums.NoteType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_beekeeper_note")
@Schema(description = "蜂农笔记实体")
public class BeekeeperNote {

    @TableId(type = IdType.AUTO)
    @Schema(description = "笔记ID")
    private Long id;

    @Schema(description = "养蜂人ID")
    private Long beekeeperId;

    @Schema(description = "笔记日期")
    private LocalDate date;

    @Schema(description = "笔记类型")
    private NoteType noteType;

    @Schema(description = "笔记内容")
    private String content;

    @Schema(description = "关联蜂箱ID列表（JSON数组）")
    private String relatedHiveIds;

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
