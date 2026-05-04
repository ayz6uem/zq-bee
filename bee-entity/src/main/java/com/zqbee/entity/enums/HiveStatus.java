package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HiveStatus {

    ACTIVE("ACTIVE", "正常"),
    QUEENLESS("QUEENLESS", "失王"),
    DISEASED("DISEASED", "患病"),
    DEAD("DEAD", "死亡"),
    ABSORBED("ABSORBED", "已合并");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static HiveStatus fromCode(String code) {
        for (HiveStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    public static boolean isHealthy(HiveStatus status) {
        return ACTIVE.equals(status);
    }

    public static boolean needsAttention(HiveStatus status) {
        return QUEENLESS.equals(status) || DISEASED.equals(status);
    }
}
