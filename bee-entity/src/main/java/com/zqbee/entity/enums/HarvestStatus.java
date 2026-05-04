package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HarvestStatus {

    EXTRACTED("EXTRACTED", "已采收"),
    TESTING("TESTING", "质检中"),
    BOTTLED("BOTTLED", "已装瓶"),
    LABELED("LABELED", "已贴标");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static HarvestStatus fromCode(String code) {
        for (HarvestStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
