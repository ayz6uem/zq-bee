package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BroodPattern {

    SOLID("SOLID", "密实"),
    PATCHY("PATCHY", "片状"),
    SPOTTY("SPOTTY", "斑点"),
    ABSENT("ABSENT", "无子脾");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static BroodPattern fromCode(String code) {
        for (BroodPattern pattern : values()) {
            if (pattern.getCode().equals(code)) {
                return pattern;
            }
        }
        return null;
    }
}
