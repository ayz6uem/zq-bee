package com.zqbee.service.dto;

import com.zqbee.entity.enums.HiveStatus;
import com.zqbee.entity.enums.HiveType;
import com.zqbee.entity.enums.PopulationEstimate;
import com.zqbee.entity.enums.QueenSource;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "蜂箱DTO")
public class HiveDTO {

    @Schema(description = "蜂箱ID")
    private Long id;

    @NotNull(message = "所属蜂场ID不能为空")
    @Schema(description = "所属蜂场ID")
    private Long apiaryId;

    @NotBlank(message = "蜂箱编号不能为空")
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

    @Schema(description = "是否超过14天未巡检")
    private Boolean inspectionOverdue;

    @Schema(description = "蜂王年龄是否超过2年")
    private Boolean queenTooOld;

    @Schema(description = "健康状态颜色：GREEN-正常/YELLOW-关注/RED-异常")
    private String healthColor;
}
