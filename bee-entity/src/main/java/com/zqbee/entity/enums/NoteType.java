package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NoteType {

    GENERAL("GENERAL", "常规记录"),
    FEEDING("FEEDING", "饲喂记录"),
    TREATMENT("TREATMENT", "治疗记录"),
    REQUEENING("REQUEENING", "换王记录"),
    SPLIT("SPLIT", "分群记录");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static NoteType fromCode(String code) {
        for (NoteType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
