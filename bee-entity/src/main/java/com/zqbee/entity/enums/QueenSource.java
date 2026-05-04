package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum QueenSource {

    PURCHASED("PURCHASED", "购买"),
    RE_QUEENED("RE_QUEENED", "人工换王"),
    NATURAL_SWARM("NATURAL_SWARM", "自然分蜂");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static QueenSource fromCode(String code) {
        for (QueenSource source : values()) {
            if (source.getCode().equals(code)) {
                return source;
            }
        }
        return null;
    }
}
