package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum QueenSeen {

    YES("YES", "看到蜂王"),
    NO("NO", "未看到蜂王"),
    NOT_CHECKED("NOT_CHECKED", "未检查");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static QueenSeen fromCode(String code) {
        for (QueenSeen value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
