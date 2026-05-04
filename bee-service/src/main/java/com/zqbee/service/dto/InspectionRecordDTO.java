package com.zqbee.service.dto;

import com.zqbee.entity.enums.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "巡检记录DTO")
public class InspectionRecordDTO {

    @Schema(description = "巡检记录ID")
    private Long id;

    @NotNull(message = "蜂箱ID不能为空")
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

    @Schema(description = "观察到的病虫害")
    private List<String> pests;

    @Schema(description = "蜂群性情")
    private Temperament temperament;

    @Schema(description = "是否需要饲喂")
    private YesNo feedRequired;

    @Schema(description = "饲喂类型")
    private FeedType feedType;

    @Schema(description = "采取的措施")
    private List<String> actionTaken;

    @Schema(description = "巡检照片")
    private List<String> images;

    @Schema(description = "备注")
    private String notes;

    @Schema(description = "下次巡检日期")
    private LocalDate nextInspectionDate;

    @Schema(description = "是否快速模式（仅录入异常项）")
    private Boolean quickMode;
}
