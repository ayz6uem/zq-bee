package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HoneyStores {

    NONE("NONE", "无蜜"),
    LOW("LOW", "少量"),
    MODERATE("MODERATE", "中等"),
    HIGH("HIGH", "充足");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static HoneyStores fromCode(String code) {
        for (HoneyStores stores : values()) {
            if (stores.getCode().equals(code)) {
                return stores;
            }
        }
        return null;
    }
}
