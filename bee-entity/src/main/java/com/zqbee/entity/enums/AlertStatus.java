package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AlertStatus {

    ACTIVE("ACTIVE", "待处理"),
    RESOLVED("RESOLVED", "已解决");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static AlertStatus fromCode(String code) {
        for (AlertStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
