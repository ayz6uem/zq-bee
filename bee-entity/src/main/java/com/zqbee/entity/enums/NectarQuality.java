package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NectarQuality {

    EXCELLENT("EXCELLENT", "优秀"),
    GOOD("GOOD", "良好"),
    FAIR("FAIR", "一般"),
    POOR("POOR", "较差");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static NectarQuality fromCode(String code) {
        for (NectarQuality quality : values()) {
            if (quality.getCode().equals(code)) {
                return quality;
            }
        }
        return null;
    }
}
