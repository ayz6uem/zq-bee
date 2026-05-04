package com.zqbee.service.dto;

import com.zqbee.entity.enums.HoneyType;
import com.zqbee.entity.enums.ProductStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "蜂蜜产品DTO")
public class ProductDTO {

    @Schema(description = "产品ID")
    private Long id;

    @NotBlank(message = "采蜜批次号不能为空")
    @Schema(description = "采蜜批次号")
    private String harvestBatchNo;

    @NotBlank(message = "产品名称不能为空")
    @Schema(description = "产品名称")
    private String name;

    @Schema(description = "蜂蜜类型")
    private HoneyType honeyType;

    @Min(value = 1, message = "重量必须大于0")
    @Schema(description = "重量（克）")
    private Integer weightGrams;

    @Min(value = 1, message = "价格必须大于0")
    @Schema(description = "价格（分）")
    private Integer price;

    @Schema(description = "产地描述")
    private String origin;

    @Schema(description = "蜜源花种")
    private String floraSource;

    @Schema(description = "采收季节")
    private String harvestSeason;

    @Schema(description = "保质期（天）")
    private Integer shelfLife;

    @Schema(description = "存储建议")
    private String storageAdvice;

    @Schema(description = "产品图片列表")
    private List<String> images;

    @Schema(description = "溯源码")
    private String traceCode;

    @Schema(description = "二维码URL或Base64")
    private String qrCodeUrl;

    @Schema(description = "产品状态")
    private ProductStatus status;
}
