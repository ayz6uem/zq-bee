package com.zqbee.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "溯源信息DTO")
public class TraceInfoDTO {

    @Schema(description = "溯源码")
    private String traceCode;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "蜂蜜类型")
    private String honeyType;

    @Schema(description = "重量（克）")
    private Integer weightGrams;

    @Schema(description = "蜂场信息")
    private ApiaryInfo apiary;

    @Schema(description = "采蜜记录")
    private HarvestInfo harvest;

    @Schema(description = "蜜源花种")
    private String floraSource;

    @Schema(description = "质检报告列表")
    private List<QualityTestInfo> qualityTests;

    @Schema(description = "蜂农信息")
    private BeekeeperInfo beekeeper;

    @Schema(description = "采收季节")
    private String harvestSeason;

    @Schema(description = "保质期（天）")
    private Integer shelfLife;

    @Schema(description = "存储建议")
    private String storageAdvice;

    @Schema(description = "是否所有质检通过")
    private Boolean allQualityPassed;

    @Data
    public static class ApiaryInfo {
        private String name;
        private String location;
        private Double altitude;
        private String environmentType;
        private List<String> surroundingFlora;
        private List<String> images;
    }

    @Data
    public static class HarvestInfo {
        private LocalDate harvestDate;
        private Double weightKg;
        private Double moistureContent;
        private String color;
        private String flavor;
        private String extractionMethod;
        private String batchNo;
    }

    @Data
    public static class QualityTestInfo {
        private String testType;
        private String result;
        private String standard;
        private Boolean passed;
        private String labName;
        private String reportUrl;
    }

    @Data
    public static class BeekeeperInfo {
        private String name;
        private String contact;
        private String experience;
    }
}
