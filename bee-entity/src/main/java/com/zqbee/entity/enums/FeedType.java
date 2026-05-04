package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FeedType {

    SUGAR_SYRUP("SUGAR_SYRUP", "糖浆"),
    POLLEN_PATTY("POLLEN_PATTY", "花粉饼");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static FeedType fromCode(String code) {
        for (FeedType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
