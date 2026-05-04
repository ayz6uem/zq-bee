package com.zqbee.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Schema(description = "数据统计DTO")
public class StatisticsDTO {

    @Schema(description = "各蜂场产量对比")
    private List<ApiaryProduction> apiaryProductions;

    @Schema(description = "年度蜂蜜产量趋势")
    private List<MonthlyProduction> yearlyTrend;

    @Schema(description = "蜂群健康率（健康蜂箱占比）")
    private Double healthRate;

    @Schema(description = "各蜜源花种产量占比")
    private List<HoneyTypeProduction> honeyTypeProductions;

    @Schema(description = "巡检频率统计")
    private InspectionFrequency inspectionFrequency;

    @Data
    public static class ApiaryProduction {
        private Long apiaryId;
        private String apiaryName;
        private Double totalWeightKg;
        private Integer hiveCount;
    }

    @Data
    public static class MonthlyProduction {
        private Integer year;
        private Integer month;
        private Double totalWeightKg;
    }

    @Data
    public static class HoneyTypeProduction {
        private String honeyType;
        private Double totalWeightKg;
        private BigDecimal percentage;
    }

    @Data
    public static class InspectionFrequency {
        private Integer totalInspections;
        private Double avgInspectionIntervalDays;
        private Integer overdueCount;
        private Map<String, Integer> byMonth;
    }
}
