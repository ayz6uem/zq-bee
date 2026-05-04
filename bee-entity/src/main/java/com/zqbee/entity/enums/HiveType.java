package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HiveType {

    LANGSTROTH("LANGSTROTH", "朗氏蜂箱"),
    TOP_BAR("TOP_BAR", "顶条蜂箱"),
    LOG_HIVE("LOG_HIVE", "原木蜂箱"),
    NATIONAL("NATIONAL", "国家标准蜂箱");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static HiveType fromCode(String code) {
        for (HiveType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
