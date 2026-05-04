package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PopulationEstimate {

    WEAK("WEAK", "弱群"),
    MODERATE("MODERATE", "中等"),
    STRONG("STRONG", "强群"),
    SUPER_STRONG("SUPER_STRONG", "超强群");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static PopulationEstimate fromCode(String code) {
        for (PopulationEstimate estimate : values()) {
            if (estimate.getCode().equals(code)) {
                return estimate;
            }
        }
        return null;
    }
}
