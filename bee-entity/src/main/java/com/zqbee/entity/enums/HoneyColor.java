package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HoneyColor {

    WHITE("WHITE", "白色"),
    LIGHT_AMBER("LIGHT_AMBER", "浅琥珀色"),
    AMBER("AMBER", "琥珀色"),
    DARK("DARK", "深色");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static HoneyColor fromCode(String code) {
        for (HoneyColor color : values()) {
            if (color.getCode().equals(code)) {
                return color;
            }
        }
        return null;
    }
}
