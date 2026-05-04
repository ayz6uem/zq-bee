package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum QueenCells {

    PRESENT("PRESENT", "有王台"),
    ABSENT("ABSENT", "无王台");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static QueenCells fromCode(String code) {
        for (QueenCells cells : values()) {
            if (cells.getCode().equals(code)) {
                return cells;
            }
        }
        return null;
    }
}
