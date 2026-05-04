package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum YesNo {

    YES("YES", "是"),
    NO("NO", "否");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static YesNo fromCode(String code) {
        for (YesNo value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    public static YesNo fromBoolean(boolean value) {
        return value ? YES : NO;
    }

    public boolean toBoolean() {
        return YES.equals(this);
    }
}
