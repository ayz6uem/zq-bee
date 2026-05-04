package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AlertSeverity {

    LOW("LOW", "低"),
    MEDIUM("MEDIUM", "中"),
    HIGH("HIGH", "高"),
    CRITICAL("CRITICAL", "紧急");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static AlertSeverity fromCode(String code) {
        for (AlertSeverity severity : values()) {
            if (severity.getCode().equals(code)) {
                return severity;
            }
        }
        return null;
    }

    public boolean isCritical() {
        return CRITICAL.equals(this);
    }

    public boolean needsImmediateAction() {
        return HIGH.equals(this) || CRITICAL.equals(this);
    }
}
