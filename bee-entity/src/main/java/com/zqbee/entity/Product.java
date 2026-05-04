package com.zqbee.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqbee.entity.enums.HoneyType;
import com.zqbee.entity.enums.ProductStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_product")
@Schema(description = "蜂蜜产品实体")
public class Product {

    @TableId(type = IdType.AUTO)
    @Schema(description = "产品ID")
    private Long id;

    @Schema(description = "采蜜批次号")
    private String harvestBatchNo;

    @Schema(description = "产品名称")
    private String name;

    @Schema(description = "蜂蜜类型")
    private HoneyType honeyType;

    @Schema(description = "重量（克）")
    private Integer weightGrams;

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

    @Schema(description = "产品图片（JSON数组）")
    private String images;

    @Schema(description = "溯源码")
    private String traceCode;

    @Schema(description = "二维码URL或Base64")
    private String qrCodeUrl;

    @Schema(description = "产品状态")
    private ProductStatus status;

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
