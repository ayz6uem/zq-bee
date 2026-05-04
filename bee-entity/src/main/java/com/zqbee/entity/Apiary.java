package com.zqbee.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqbee.entity.enums.ApiaryStatus;
import com.zqbee.entity.enums.EnvironmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_apiary")
@Schema(description = "蜂场实体")
public class Apiary {

    @TableId(type = IdType.AUTO)
    @Schema(description = "蜂场ID")
    private Long id;

    @Schema(description = "蜂场名称")
    private String name;

    @Schema(description = "养蜂人ID")
    private Long beekeeperId;

    @Schema(description = "位置信息（JSON：经纬度+详细地址）")
    private String location;

    @Schema(description = "海拔高度（米）")
    private Double altitude;

    @Schema(description = "环境类型")
    private EnvironmentType environmentType;

    @Schema(description = "蜂箱数量")
    private Integer hiveCount;

    @Schema(description = "建立日期")
    private LocalDate establishedDate;

    @Schema(description = "周边蜜源植物（JSON数组）")
    private String surroundingFlora;

    @Schema(description = "蜂场状态")
    private ApiaryStatus status;

    @Schema(description = "图片（JSON数组）")
    private String images;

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
