package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EnvironmentType {

    MOUNTAIN("MOUNTAIN", "山地"),
    PLAIN("PLAIN", "平原"),
    FOREST("FOREST", "森林"),
    ORCHARD("ORCHARD", "果园"),
    WETLAND("WETLAND", "湿地");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static EnvironmentType fromCode(String code) {
        for (EnvironmentType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
