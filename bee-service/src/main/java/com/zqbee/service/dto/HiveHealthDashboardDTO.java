package com.zqbee.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "蜂箱健康看板DTO")
public class HiveHealthDashboardDTO {

    @Schema(description = "总蜂箱数")
    private Integer totalHives;

    @Schema(description = "正常蜂箱数")
    private Integer healthyCount;

    @Schema(description = "需要关注蜂箱数")
    private Integer attentionCount;

    @Schema(description = "异常蜂箱数")
    private Integer abnormalCount;

    @Schema(description = "超过14天未巡检的蜂箱数")
    private Integer overdueInspectionCount;

    @Schema(description = "蜂王年龄超过2年的蜂箱数")
    private Integer oldQueenCount;

    @Schema(description = "活跃预警数")
    private Integer activeAlertCount;

    @Schema(description = "蜂箱健康列表")
    private List<HiveHealthItem> hiveHealthItems;

    @Data
    public static class HiveHealthItem {
        private Long hiveId;
        private String hiveNo;
        private Long apiaryId;
        private String apiaryName;
        private String healthColor;
        private String status;
        private Boolean inspectionOverdue;
        private Boolean queenTooOld;
        private Integer activeAlertCount;
    }
}
