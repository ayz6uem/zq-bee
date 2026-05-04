package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExtractionMethod {

    COLD_PRESSED("COLD_PRESSED", "冷榨"),
    HOT_EXTRACTED("HOT_EXTRACTED", "热榨");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static ExtractionMethod fromCode(String code) {
        for (ExtractionMethod method : values()) {
            if (method.getCode().equals(code)) {
                return method;
            }
        }
        return null;
    }
}
