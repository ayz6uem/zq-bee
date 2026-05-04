package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Temperament {

    DOCILE("DOCILE", "温顺"),
    NORMAL("NORMAL", "正常"),
    AGGRESSIVE("AGGRESSIVE", "凶猛");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static Temperament fromCode(String code) {
        for (Temperament temperament : values()) {
            if (temperament.getCode().equals(code)) {
                return temperament;
            }
        }
        return null;
    }
}
