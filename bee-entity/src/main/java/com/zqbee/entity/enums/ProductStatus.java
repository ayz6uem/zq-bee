package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProductStatus {

    IN_STOCK("IN_STOCK", "库存中"),
    SOLD_OUT("SOLD_OUT", "已售罄"),
    OFF_SHELF("OFF_SHELF", "已下架");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static ProductStatus fromCode(String code) {
        for (ProductStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
