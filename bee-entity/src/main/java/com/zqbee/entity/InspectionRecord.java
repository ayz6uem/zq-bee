package com.zqbee.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqbee.entity.enums.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_inspection_record")
@Schema(description = "巡检记录实体")
public class InspectionRecord {

    @TableId(type = IdType.AUTO)
    @Schema(description = "巡检记录ID")
    private Long id;

    @Schema(description = "蜂箱ID")
    private Long hiveId;

    @Schema(description = "巡检人ID")
    private Long inspectorId;

    @Schema(description = "巡检日期")
    private LocalDate inspectionDate;

    @Schema(description = "天气情况")
    private String weatherCondition;

    @Schema(description = "温度（摄氏度）")
    private Double temperature;

    @Schema(description = "是否看到蜂王")
    private QueenSeen queenSeen;

    @Schema(description = "子脾状态")
    private BroodPattern broodPattern;

    @Schema(description = "蜜储量")
    private HoneyStores honeyStores;

    @Schema(description = "蜂群数量")
    private Integer populationLevel;

    @Schema(description = "王台检查")
    private QueenCells queenCells;

    @Schema(description = "观察到的病虫害（JSON数组：瓦螨/巢虫/白垩病/美洲幼虫腐臭病等）")
    private String pests;

    @Schema(description = "蜂群性情")
    private Temperament temperament;

    @Schema(description = "是否需要饲喂")
    private YesNo feedRequired;

    @Schema(description = "饲喂类型")
    private FeedType feedType;

    @Schema(description = "采取的措施（JSON数组：加脾/减脾/换王/喂糖浆/用药等）")
    private String actionTaken;

    @Schema(description = "巡检照片（JSON数组）")
    private String images;

    @Schema(description = "备注")
    private String notes;

    @Schema(description = "下次巡检日期")
    private LocalDate nextInspectionDate;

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
