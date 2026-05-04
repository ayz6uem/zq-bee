package com.zqbee.service.dto;

import com.zqbee.entity.enums.ApiaryStatus;
import com.zqbee.entity.enums.EnvironmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "蜂场DTO")
public class ApiaryDTO {

    @Schema(description = "蜂场ID")
    private Long id;

    @NotBlank(message = "蜂场名称不能为空")
    @Schema(description = "蜂场名称")
    private String name;

    @NotNull(message = "养蜂人ID不能为空")
    @Schema(description = "养蜂人ID")
    private Long beekeeperId;

    @Schema(description = "位置信息")
    private LocationDTO location;

    @Schema(description = "海拔高度（米）")
    private Double altitude;

    @Schema(description = "环境类型")
    private EnvironmentType environmentType;

    @Schema(description = "蜂箱数量")
    private Integer hiveCount;

    @Schema(description = "建立日期")
    private LocalDate establishedDate;

    @Schema(description = "周边蜜源植物")
    private List<String> surroundingFlora;

    @Schema(description = "蜂场状态")
    private ApiaryStatus status;

    @Schema(description = "图片列表")
    private List<String> images;

    @Data
    public static class LocationDTO {
        private Double longitude;
        private Double latitude;
        private String address;
    }
}
